package io.void.harness.data

import androidx.annotation.StringRes
import io.void.harness.R

/**
 * The Pi extensions ᴠᴏɪᴅ x bundles, which Settings can turn off. Each one's source is the APK asset [asset]
 * (`host/build.ts` bundles it), which the host's `ensure` installs under [id]. [usesRuntimePackages] marks one that
 * imports packages the bundled `pi/package.json` installs, which `ensure` installs inside that runtime so Node finds them.
 */
internal enum class BundledExtension(
  val id: String,
  @StringRes val title: Int,
  @StringRes val summary: Int,
  val asset: String,
  val usesRuntimePackages: Boolean = false,
) {
  Todo(
    "void-todo",
    R.string.settings_extension_todo,
    R.string.settings_extension_todo_summary,
    asset = "void-extensions/void-todo.js",
  ),

  /** pi-ask-user's `ask_user` tool: the agent asks a question with choices and the chat shows it as a card. */
  AskUser(
    "void-ask-user",
    R.string.settings_extension_ask_user,
    R.string.settings_extension_ask_user_summary,
    asset = "void-extensions/void-ask-user.js",
  ),

  /** Hands tasks to subagents that run in parallel; the app follows, steers and stops them. */
  Subagents(
    "void-subagents",
    R.string.settings_extension_subagents,
    R.string.settings_extension_subagents_summary,
    asset = "void-extensions/void-subagents.js",
  ),

  /** Runs shell commands past the agent's turn; it tells the app over ᴠᴏɪᴅ x's channel while they run. */
  Background(
    "void-background",
    R.string.settings_extension_background,
    R.string.settings_extension_background_summary,
    asset = "void-extensions/void-background.js",
  ),

  /** pi-web-access, vendored in `host/src/pi-extensions/void-web-access`. */
  WebAccess(
    "void-web-access",
    R.string.settings_extension_web_access,
    R.string.settings_extension_web_access_summary,
    asset = "void-extensions/void-web-access.js",
    usesRuntimePackages = true,
  ),
}
