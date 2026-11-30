import { HostError, loadPi } from "../env.js";
import type { JsonObject } from "../framing.js";
import type { ModeContext } from "../mode.js";
import { openSettings } from "../settings.js";

/** Pi's four transcript notices, in the order the app shows them. */
const NOTICE_KEYS = ["cacheMisses", "cacheWarming", "compactionCosts", "reasoningDrops"] as const;
type NoticeKey = (typeof NOTICE_KEYS)[number];

function isNoticeKey(value: unknown): value is NoticeKey {
  return typeof value === "string" && (NOTICE_KEYS as readonly string[]).includes(value);
}

/**
 * Pi's transcript notice switches. With no `key`/`value`, reports all four; with a pair, changes that one notice and
 * reports all four after Pi's write has landed. Pi keeps the other notices following their defaults.
 */
export async function noticeSettings(ctx: ModeContext): Promise<JsonObject> {
  const { key, value } = ctx.params;
  let change: { key: NoticeKey; value: boolean } | undefined;
  if (key !== undefined || value !== undefined) {
    if (!isNoticeKey(key)) throw new HostError("bad_params", `Unknown transcript notice ${String(key)}`);
    if (typeof value !== "boolean") throw new HostError("bad_params", "A transcript notice must be true or false");
    change = { key, value };
  }
  const settings = openSettings(ctx, await loadPi(ctx.env.root));
  if (change !== undefined) {
    settings.manager.setNotice(change.key, change.value);
    await settings.manager.flush();
    const [failure] = settings.manager.drainErrors();
    if (failure !== undefined) throw failure.error;
  }
  const notices = settings.manager.getNotices();
  return { values: Object.fromEntries(NOTICE_KEYS.map((notice) => [notice, notices[notice]])) };
}
