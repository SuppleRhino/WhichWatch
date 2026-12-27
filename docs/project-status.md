# WhichWatch — project status

Updated: 27 December 2026

## Where things stand

- **Phase:** **Version 0.1.0 rebuilt from scratch against the finalised concept boards and installed on the emulator.** The UI layer (theme, components, all screens, navigation, view model) was rewritten fresh; the tested data, rules, storage, photo and reminder layers were kept.
- **Widget:** removed entirely (provider, layout, resources, manifest receiver, strings, view-model hooks). The concept boards no longer show a widget panel. Home-screen widget is deferred (see `docs/build-plan.md` Phase 6).
- **Verified build:** `gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease` → BUILD SUCCESSFUL. 48 unit tests pass (PaletteContrastTest 5, TypeScaleTest 3, RulesTest 13, CatalogTest 7, CropMathTest 5, ReminderPlannerTest 3, BackupCodecTest 12). Lint: 0 errors, 6 warnings (pinned dependency notices and the required `mipmap-anydpi-v26` folder).
- **Verified on the API 37 emulator (this build):** empty Today state with marker key; Today with active watches (tiles, selection, logos, bottom CTA); Collection (header `+ Add watch`, search, wrapping chips in board order, cards, sort); Summary (tabs, arrows, stats panel, wear register, ranking, dust/sell, insights); Calendar (52dp day cells); Watch detail (hero photo button, status text, specs, history, delete); Add watch form (photo actions inside the empty square, fields, type chips, validation, save); Settings (appearance, reminder time, thresholds, data, marker key); Rally Chrono headline "What's on your wrist today?"; add-watch persistence.
- **Widget-free package check:** `dumpsys package` shows no widget provider and no `INTERNET` permission.
- **Still open:** API 26 emulator smoke test, TalkBack pass, reboot receiver, notification tap deep-link by hand, notification permission denial path on a fresh install. See the `[~]` lines in `docs/build-plan.md`.

## Button and element locations (from the finalised boards)

| Element | Where it sits |
|---|---|
| Brand mark + `WhichWatch.` wordmark | Top-left of the app bar on every main screen |
| Settings icon | Top-right of the app bar, 48dp target |
| Today heading + lede | Below the date line; heading is "What are you wearing today?" (Rally Chrono: "What's on your wrist today?") |
| Today tiles | 2-column grid, rounded 12dp squares, bezel + name + LCD strip |
| Today `Log N watches` button | Full-width at the bottom of the screen, above the bottom nav |
| Today `Not today` | Centred directly under the CTA (hidden once a wear is logged) |
| Collection title + count | Top-left of the content, `+ Add watch` aligned right on the same row |
| Collection search | Directly under the title row |
| Collection filter chips | Wrapping row under search: All, Automatic, Manual, Spring Drive, Quartz, Solar, Kinetic, Other |
| Collection sort | Right-aligned row above the card grid |
| Summary period tabs | Under the title; prev/next arrows flank the period label |
| Summary most-worn count | Right-aligned on the row title |
| Sell prompt | Full-width panel between Collecting dust and Rotation insights |
| Add/Edit photo actions (no photo) | Inside the 220dp "No photo yet" square: Choose photo, then Take photo |
| Add/Edit photo actions (photo set) | Under the crop preview: slider, reset link, Choose/Take/Remove |
| Watch detail edit/delete | Edit icon top-right; Edit watch and Delete watch buttons at the bottom |
| Bottom navigation | Fixed at the bottom of the four main screens only (Today, Collection, Summary, Calendar) |

## Decisions log

| Date | Decision | Where it lives |
|---|---|---|
| 27 Dec 2026 | v1 scope locked, including delete-history checkbox, thresholds, rotation insights, backup/restore, no cost/price or service tracking | `docs/functional-plan.md` |
| 27 Dec 2026 | Palette: `#114B5F` `#7F557D` `#58B09C` `#FCBF49` `#CAF7E2` | `docs/design-notes.md` |
| 27 Dec 2026 | Mint Dial chosen as base; all three boards kept as in-app themes | `docs/design-notes.md` |
| 27 Dec 2026 | Typography direction: 80s Japanese watch design; Module 7 selected (Michroma, M PLUS 1, Departure Mono, DSEG7 Classic) | `docs/design-notes.md` |
| 27 Dec 2026 | One logo for all themes: Mint Dial porcelain emblem + `WhichWatch.` wordmark everywhere | `docs/design-notes.md` |
| 27 Dec 2026 | Round chapter-ring bezels with four semantic triangle markers; 14-segment LCD bars; 7-day wear register | `docs/design-notes.md` |
| 27 Dec 2026 | Catalog-first Collection: "N watches in your catalog", header `+ Add watch`, "Search your catalog", catalog empty state | `docs/functional-plan.md` |
| 27 Dec 2026 | Bezel marker encodes status by position and colour (top Sea Green, left Gold, bottom Plum, right black); precedence never worn > sell > dust > recently worn; 2×2 key on every board and in the app | `docs/design-notes.md` |
| 27 Dec 2026 | Cut-corner tile silhouette dropped; standard rounded squares with a small 12px/12dp radius | `docs/design-notes.md` |
| 27 Dec 2026 | UX review (76/100) floors: 14sp body / 10sp labels, min-heights + scrolling, 44–48dp targets, ≥3:1 edges, mandatory marker keyline, accessible bezel labels, wrapping chips, stacked ranking rows, "This week" register | `docs/design-notes.md` |
| 27 Dec 2026 | Photo action buttons moved inside the "No photo yet" square when no photo is chosen | `app/src/main/java/.../ui/screens/WatchFormScreen.kt` |
| 27 Dec 2026 | Home-screen widget dropped entirely and deferred | `docs/build-plan.md` Phase 6 |
| 27 Dec 2026 | Version 0.1.0 rebuilt from scratch against the finalised boards; UI layer re-authored, tested data/rules/reminder layers kept | this file |

## Next

1. Polish pass: every flow in all three themes at 1.3×+ font scale; TalkBack pass; notification tap deep-link and permission denial.
2. API 26 emulator smoke test and reboot receiver test.
