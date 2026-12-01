# Void X → Material 3 Expressive design brief

Mode: **map onto the existing theme** (keep Void's six curated palettes, fonts, and VoidTokens; add M3E behaviour with Void's tokens). No dependency upgrades, no brand replacement.

## Product & audience
**ᴠᴏɪᴅ x** — an Android agent terminal / chat app (Pi agent) for power users. Opens to a workspace of panes; core flows are chat, settings, backups, extensions.

## Main action
Send a message / start a chat — one prominent filled primary action per screen.

## Screen plan
| Screen | Pattern | Hero | Main action | Expressive moment |
|---|---|---|---|---|
| MainScreen (hub) | 1 Hub | Session count / next chat card | New chat (+ FAB) | Tonal "up next" hero card |
| ChatScreen | 3 Detail | Last assistant value / context meter | Send (composer) | Press morph on send |
| SettingsScreen | 7 Settings | Profile hero (theme card) | Theme mode segment | Grouped segments morph |

## Motion scheme
**Standard** (productivity/utility): no visible bounce, spatial springs for movement, effects springs for colour. One expressive moment per screen (hero card).

## Shape per entity
People / sessions = `cookie9`; settings groups = `shape-xl`; pressables = pill (`shape-full`).

## States
Every screen keeps loading, empty, error, offline, success using Void's existing Snackbar + ErrorPanel patterns.

## Accessibility baseline
48dp targets, tap/keyboard alternatives for every gesture, icon names, 4.5:1 text / 3:1 non-text contrast, font scale to 200%, reduced-motion respected, RTL mirroring.
