import { chmod, mkdir, readdir, readFile, writeFile } from "node:fs/promises";
import path from "node:path";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { isNpmNetworkError } from "../src/modes/ensure.js";
import { type Dirs, installFakePi, makeDirs, PACKAGE_JSON, PI_VERSION, removeDirs, runMode, writeRuntimeManifest } from "./harness.js";

describe("npm network errors", () => {
  it("recognizes npm's reports of an unreachable registry and nothing else", () => {
    // Lines npm printed on the emulator with Wi-Fi and mobile data off.
    expect(isNpmNetworkError("npm error network In most cases you are behind a proxy or have bad network settings.")).toBe(true);
    expect(isNpmNetworkError("npm error code EAI_AGAIN")).toBe(true);
    expect(isNpmNetworkError("npm error code ECONNRESET")).toBe(true);
    expect(isNpmNetworkError("npm error code EINTEGRITY")).toBe(false);
    expect(isNpmNetworkError("npm error code ENOSPC")).toBe(false);
    expect(isNpmNetworkError("added 1 package: network-utils")).toBe(false);
  });
});

const PACKAGE_LOCK = JSON.stringify({ name: "void-pi-runtime", lockfileVersion: 3 });

describe("ensure mode", () => {
  let dirs: Dirs;

  /** Runs ensure against the matching install from `beforeEach`, so it skips npm. */
  function ensure(voidExtensions: unknown[] = []): Promise<unknown> {
    return runMode("ensure", dirs, { packageJson: PACKAGE_JSON, packageLock: PACKAGE_LOCK, expectedVersion: PI_VERSION, voidExtensions });
  }

  beforeEach(async () => {
    dirs = await makeDirs();
    // An install that already matches, so ensure skips npm.
    await installFakePi(dirs);
    await writeRuntimeManifest(dirs);
    await writeFile(path.join(dirs.root, "pi/package-lock.json"), PACKAGE_LOCK);
  });

  afterEach(async () => {
    await removeDirs(dirs);
  });

  it("leaves terminal Pi's config and shell profile alone", async () => {
    const terminalPi = path.join(dirs.home, ".pi/agent");
    await mkdir(terminalPi, { recursive: true });
    await writeFile(path.join(terminalPi, "settings.json"), JSON.stringify({ defaultProvider: "anthropic" }));
    const bashrc = path.join(dirs.home, ".bashrc");
    await writeFile(bashrc, "alias ll='ls -l'\n");

    const result = await ensure();

    expect(result).toMatchObject({ ok: true, data: { piVersion: PI_VERSION } });
    expect(await readFile(bashrc, "utf8")).toBe("alias ll='ls -l'\n");
    expect(await readdir(dirs.configDir)).toEqual([]);
  });

  it("installs an extension that uses runtime packages inside the runtime, and any other outside it", async () => {
    const result = await ensure([
      { name: "void-todo", source: "todo\n", usesRuntimePackages: false },
      { name: "void-web-access", source: "web\n", usesRuntimePackages: true },
    ]);

    expect(result).toMatchObject({ ok: true });
    expect(await readFile(path.join(dirs.root, "extensions/void-todo/index.js"), "utf8")).toBe("todo\n");
    expect(await readFile(path.join(dirs.root, "pi/extensions/void-web-access/index.js"), "utf8")).toBe("web\n");
  });

  it("replaces an extension an older Void installed", async () => {
    const file = path.join(dirs.root, "extensions/void-todo/index.js");
    await mkdir(path.dirname(file), { recursive: true });
    await writeFile(file, "old\n");

    await ensure([{ name: "void-todo", source: "new\n", usesRuntimePackages: false }]);

    expect(await readFile(file, "utf8")).toBe("new\n");
  });

  it("refuses an extension name that is not a plain folder name", async () => {
    const result = await ensure([{ name: "../escape", source: "x", usesRuntimePackages: false }]);

    expect(result).toMatchObject({ ok: false, code: "bad_params" });
    expect(await readdir(dirs.root)).not.toContain("escape");
  });

  it("resolves latest with npm install and reports the installed version", async () => {
    // Stands in for npm: records its arguments and installs a concrete Pi version the manifest doesn't name.
    const bin = path.join(dirs.base, "bin");
    const npmLog = path.join(dirs.base, "npm.log");
    await mkdir(bin);
    const npm = path.join(bin, "npm");
    await writeFile(
      npm,
      `#!/bin/sh
echo "$*" >> ${npmLog}
package="$PWD/node_modules/@earendil-works/pi-coding-agent"
mkdir -p "$package/dist/bundle"
echo '{"name":"@earendil-works/pi-coding-agent","version":"9.9.9","bin":{"pi":"dist/bundle/cli.js"}}' > "$package/package.json"
: > "$package/dist/bundle/cli.js"
`,
    );
    await chmod(npm, 0o755);
    const packageJson = JSON.stringify({ name: "void-pi-runtime", private: true, dependencies: { "@earendil-works/pi-coding-agent": "latest" } });
    const progress: string[] = [];

    const result = await runMode(
      "ensure",
      dirs,
      { packageJson, expectedVersion: "latest", voidExtensions: [] },
      { PATH: `${bin}:${process.env.PATH ?? ""}` },
      progress,
    );

    expect(result).toMatchObject({ ok: true, data: { piVersion: "9.9.9" } });
    expect(progress).toContain("npm install");
    expect(await readFile(npmLog, "utf8")).toMatch(/^install --ignore-scripts --no-audit --no-fund/m);
    expect(await readFile(path.join(dirs.root, "pi/package.json"), "utf8")).toBe(packageJson);
    expect(await readFile(path.join(dirs.root, "pi/package-lock.json"), "utf8").catch(() => null)).toBeNull();
  });
});
