<p align="center">
  <img src="docs/assets/void-hero.svg" alt="VOID — on-device coding agent" width="1200">
</p>

<p align="center">
  <img src="docs/assets/badge-on-device.svg" alt="On device" height="24">
  <img src="docs/assets/badge-no-cloud.svg" alt="No cloud" height="24">
  <img src="docs/assets/badge-open-source.svg" alt="Open source" height="24">
</p>

<p align="center">
  <a href="https://github.com/leloush-x/fang-harness/actions/workflows/release.yml"><img src="https://github.com/leloush-x/fang-harness/actions/workflows/release.yml/badge.svg" alt="Release"></a>
  <a href="https://github.com/leloush-x/fang-harness/releases/latest"><img src="https://img.shields.io/github/v/release/leloush-x/fang-harness" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/leloush-x/fang-harness" alt="License"></a>
</p>

<h1 align="center">ᴠᴏɪᴅ x</h1>

<p align="center"><sub>The ring breathes and a satellite orbits in browsers that animate SVG; GitHub may show a still frame.</sub></p>

**ᴠᴏɪᴅ x** is a native Android app for agentic coding. Tell it what to build or fix and it reads your code, runs commands, edits files and checks its own work — entirely on your phone. It pairs a native Jetpack Compose interface with the [Pi](https://pi.dev) coding agent inside a bundled [Wolfi OS](https://wolfi.dev) runtime. No laptop, no cloud server, no separate terminal app.

> **Upgrading from Fang Harness?** ᴠᴏɪᴅ x uses a new application id (`void.harness.io`), so it installs as a separate app. Chats, sign-ins and backups from the old package are not carried over — export anything you need from Fang Harness first.

<p align="center"><img src="docs/assets/void-divider.svg" alt="" width="260"></p>

## Contents

- [What it can do](#what-it-can-do)
- [Requirements](#requirements)
- [Install](#install)
- [First run](#first-run)
- [Usage](#usage)
- [Develop](#develop)
- [Releases](#releases)
- [License](#license)

## What it can do

| **ON DEVICE** | **NO CLOUD** | **YOUR MODEL** |
| --- | --- | --- |
| Agent, code, git and terminals run in Wolfi OS on the phone. | No laptop or server does the work for you. | Bring Claude, Gemini, Codex, Z.ai, Kimi or any OpenAI-compatible endpoint. |

### The agent

- **Runs on your phone.** Wolfi OS provides Bash, Git, Node.js and real packages (`apk add`) without root.
- **Always-current runtime.** The app installs npm dependencies from the `latest` tag at setup, so it picks up new Pi models, provider fixes and security patches without a version bump in the app.
- **Background work.** Lock the screen or switch apps: a foreground service keeps working chats, background tasks and terminal commands alive, with notifications when a chat finishes, fails or needs your answer.
- **Pi diagnostics in chat.** Configuration and session warnings from Pi appear as quiet notices in the chat, not buried in logs.
- **Transcript notices.** Settings → Agent notices exposes cache misses, cache warming, compaction costs and reasoning drops as four simple switches.

### Chat and composer

- **Streamed native UI.** Markdown with code blocks, selectable message bubbles, tool rows and a composer with autocomplete, attachments and model chips.
- **Ask cards.** When the agent needs a decision, all choices are visible in a compact grid with explicit back/forward arrows and a Submit button on the last question.
- **Message actions.** Edit a message you sent and resend it, resend it as it was, quote it, copy it, or delete it and everything after it.
- **Catch Up.** Jump back to what changed while you were away.
- **Subagents.** Parallel agent runs appear as capsules you can open, steer and stop.

### Models and providers

- **Provider manager.** Sign in to Claude, OpenAI Codex, Gemini, Z.ai Coding Plan and Kimi, or add any OpenAI-compatible endpoint with an API key.
- **Model manager.** Open a provider to see every model it offers, split into free and paid sections, with search over names and ids. A small refresh orb re-checks the endpoint: it spins while working, turns green on success and returns to rest.
- **Latest Pi catalogue.** New GPT, Gemini, Claude, Qwen and other model ids appear from Pi's catalogue; retired ids fall back with a warning instead of failing silently.

### Extensions and workbench

- **Extension control centre.** Settings → Extensions → More extensions opens a floating panel listing installed Pi packages. Toggle bundled extensions, refresh the package list, and remove installed packages with confirmation.
- **Real workbench.** Review git diffs, browse files with tree-sitter highlighting, inspect commits and open terminals inside the app.
- **Media viewer.** Open images and files from the chat.
- **Backups.** Save and restore Pi's configuration from Settings → Backups.

### Personalisation

- **Curated themes.** Seven contrast-verified palettes with a live preview, including a true black AMOLED theme and a system-following mode.
- **Modern setup.** A guided wizard with a VOID brand mark, segmented progress and pill-shaped actions. It installs Wolfi OS and Pi for you.

<p align="center"><img src="docs/assets/void-divider.svg" alt="" width="260"></p>

## Requirements

- Android 10 or newer on a 64-bit device (`arm64-v8a` or `x86_64`).
- Network access for first setup (Wolfi OS, roughly 46–49 MB) and while chats work.
- No root access and no separate terminal app.

## Install

[Download the latest APK](https://github.com/leloush-x/fang-harness/releases/latest) and open it on your phone. Each release attaches exactly one file, `void-v<VERSION>.apk`. The release notes give its size and SHA-256 so you can confirm you have the whole file.

Android will ask you to allow installs from your browser or file manager the first time. If the installer says **“the package appears to be invalid”**:

1. Compare the downloaded file's size with the release notes; a browser that saved only part of it produces this error. Download it again, or install it from a computer with `adb install -r void-v<VERSION>.apk`.
2. Check the file name ends in `.apk`, not `.apk.txt` or `.apk.zip`.
3. If another Fang Harness build is installed from a different signing key, uninstall it first (export your data first), then install this APK.

The full guide is in [docs/get-started.md](docs/get-started.md).

### Build from source

```sh
git clone https://github.com/leloush-x/fang-harness.git
cd fang-harness
./gradlew :app:installDebug
```

`installDebug` installs on the connected device or emulator; `./gradlew :app:assembleDebug` only builds an APK. The debug build is **ᴠᴏɪᴅ x Dev** (`void.harness.io.debug`) and installs beside a release with separate app data.

You need JDK 17+, Android SDK (API 37, NDK `30.0.16248370`, CMake `4.1.2`), Node.js 22.19+ and pnpm. Set `ANDROID_HOME` or `sdk.dir` in `local.properties`.

<p align="center"><img src="docs/assets/void-divider.svg" alt="" width="260"></p>

## First run

1. Open ᴠᴏɪᴅ x and tap **Get started**.
2. Let setup unpack Wolfi OS and install Pi. It takes a few minutes and explains each permission it asks for.
3. Open **Settings → Providers**, sign in to a provider or add an OpenAI-compatible endpoint, then pick a model in the chat composer.
4. Start a chat. Ask the agent to inspect a folder, change code or run a command; it works on the phone.

You can return to setup any time from **Settings → Permissions**.

## Usage

| I want to… | Where |
| --- | --- |
| Change model or thinking level | The chips above the composer, or **Settings → Providers** for the full model list |
| Add or remove an extension | **Settings → Extensions → More extensions** |
| Change theme | **Settings → Appearance** — pick a palette and watch the preview |
| Work on a different folder | The workspace/chat header, or add a workspace from the sidebar |
| See what changed while away | **Catch Up** |
| Check or restore a backup | **Settings → Backups** |
| Inspect files, git diffs and commits | The workbench tabs above the composer |
| Open a terminal | The terminal tab in a workspace |
| Read open-source licenses | **Settings → About → Open-source licenses** |

### Tips

- Tap a model section header to expand or collapse it. Search filters both free and paid models.
- The refresh orb next to a provider's model list re-checks the endpoint; green means the list was fetched successfully.
- On an ask card, pick choices and use the arrows to move between questions; the last page uses **Submit**.
- In Settings → Agent notices, enable only the notices you want to see in a chat.
- A working chat keeps its agent alive; idle chats release it to save battery. Use **Chat actions → Reload agent** after editing configuration files.

<p align="center"><img src="docs/assets/void-divider.svg" alt="" width="260"></p>

## Develop

Run the full gate (ktlint, detekt, Android lint, unit tests and host checks):

```sh
./gradlew check
```

Build a debug APK:

```sh
./gradlew :app:assembleDebug
```

Check the host runtime only:

```sh
cd host && pnpm install --no-frozen-lockfile && pnpm run check
```

Gradle properties `fang.versionName` and `fang.versionCode` are set by the release workflow; local builds don't need them.

## Releases

Every push to `main` runs the full check, builds and signs an APK, publishes it as `v0.1.N`, and downloads the published file again to verify it byte-for-byte. The signed APK carries v1, v2 and v3 signatures, is aligned for 16 KB memory pages, and must contain the bundled host and runtimes before a release is accepted. No key means no release — an unsigned APK can't be installed.

## License

ᴠᴏɪᴅ x is released under the [MIT License](LICENSE). Third-party code, fonts, icons and native libraries keep their own licenses; see **Settings → About → Open-source licenses** in the app. The credits name each upstream source, version and license.
