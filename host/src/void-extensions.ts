import { createHash } from "node:crypto";
import { mkdir, readFile, rename, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import { HostError } from "./env.js";
import { isObject, type JsonObject } from "./framing.js";

/** Where a Pi extension Void ships lives, as `ensure` installs it and `rpc` finds it. */
interface ExtensionLocation {
  name: string;
  /** Whether the extension imports packages that `ensure` installs in Void's Pi runtime. */
  usesRuntimePackages: boolean;
}

/** An extension's source, which `ensure` installs (`host/build.ts` bundles each). */
export interface VoidExtension extends ExtensionLocation {
  source: string;
}

/** An extension a chat loads, by the SHA-256 (lowercase hex) of the source Void ships. */
export interface VoidExtensionFingerprint extends ExtensionLocation {
  sha256: string;
}

function isLocation(item: unknown): item is ExtensionLocation & JsonObject {
  return (
    isObject(item) &&
    typeof item.name === "string" &&
    /^[a-z0-9][a-z0-9-]*$/.test(item.name) &&
    typeof item.usesRuntimePackages === "boolean"
  );
}

/** The `ensure` parameter `voidExtensions`: every extension Void ships, enabled or not, with a plain folder name. */
export function voidExtensionsParam(params: JsonObject): VoidExtension[] {
  const value = params.voidExtensions;
  if (!Array.isArray(value) || !value.every((item): item is VoidExtension => isLocation(item) && typeof item.source === "string")) {
    throw new HostError(
      "bad_params",
      'Parameter "voidExtensions" must be an array of { name, source, usesRuntimePackages } with plain names',
    );
  }
  return value;
}

/** The `rpc` parameter `voidExtensions`: the extensions the user left on, each with a plain folder name. */
export function voidExtensionFingerprintsParam(params: JsonObject): VoidExtensionFingerprint[] {
  const value = params.voidExtensions;
  const valid = Array.isArray(value) && value.every((item): item is VoidExtensionFingerprint => isLocation(item) && typeof item.sha256 === "string");
  if (!valid) {
    throw new HostError(
      "bad_params",
      'Parameter "voidExtensions" must be an array of { name, sha256, usesRuntimePackages } with plain names',
    );
  }
  return value;
}

/**
 * An extension's `index.js`. One that uses runtime packages goes inside the runtime, where Node finds them and imports
 * the file natively. Any other stays outside, where Pi's loader transpiles it and hands its `@earendil-works/*` and
 * `typebox` imports Pi's own loaded copies instead of loading second ones.
 */
function extensionPath(root: string, { name, usesRuntimePackages }: ExtensionLocation): string {
  return usesRuntimePackages ? join(root, "pi", "extensions", name, "index.js") : join(root, "extensions", name, "index.js");
}

/**
 * Writes each extension to its `index.js`. A file is rewritten only when its source changed, and through a rename, so
 * a chat's Pi starting at the same time never loads half a file.
 */
export async function installVoidExtensions(root: string, extensions: VoidExtension[]): Promise<void> {
  for (const extension of extensions) {
    const path = extensionPath(root, extension);
    if ((await readFile(path, "utf8").catch(() => null)) === extension.source) continue;
    await mkdir(dirname(path), { recursive: true });
    const temporary = `${path}.${process.pid}.tmp`;
    await writeFile(temporary, extension.source);
    await rename(temporary, path);
  }
}

/**
 * The installed `index.js` of each extension, for Pi's `--extension`, or null when one is missing or differs from the
 * source Void ships, which `ensure` then installs.
 */
export async function installedVoidExtensionFiles(
  root: string,
  fingerprints: VoidExtensionFingerprint[],
): Promise<{ name: string; path: string }[] | null> {
  const files: { name: string; path: string }[] = [];
  for (const fingerprint of fingerprints) {
    const path = extensionPath(root, fingerprint);
    const installed = await readFile(path).catch(() => null);
    if (installed === null || createHash("sha256").update(installed).digest("hex") !== fingerprint.sha256) return null;
    files.push({ name: fingerprint.name, path });
  }
  return files;
}
