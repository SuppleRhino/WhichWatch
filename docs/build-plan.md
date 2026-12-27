# WhichWatch — v1 build plan

This is the executable plan for v1. Scope and behaviour are defined in `docs/functional-plan.md`; visual decisions live in `docs/design-notes.md`. If the two disagree, the functional plan wins on behaviour and the design notes win on colour, type and layout.

Status legend: `[ ]` not started · `[~]` in progress · `[x]` done.

## Stack and conventions

Mirror UpperCask so both apps are maintained the same way:

- Kotlin + Jetpack Compose + Material 3, single-activity.
- AGP 9.5.x, Kotlin 2.4.x, Compose BOM 2026.12.x, compileSdk/targetSdk 37, **minSdk 26** (Android 8.0), Java 17.
- Persistence like UpperCask: `kotlinx.serialization` JSON via a `LocalStore` backed by app-private files; no database dependency in v1. Data volumes are tiny (watches, wear-days, settings).
- Photos: app-private storage, originals never modified, derived square thumbnails cached separately, EXIF orientation read with `androidx.exifinterface`.
- Manifest: **no `INTERNET` permission**, `allowBackup="false"`, backups only through the system file picker (SAF).
- Package: `com.supplerhino.whichwatch` (matches existing developer namespace; rename only if asked).
- Tests: JUnit for date maths, unworn clock, ranking, thresholds and backup round-trip; contrast assertions in a `PaletteContrastTest` like UpperCask (text AA pairs plus non-text 3:1 checks for card/panel edges and marker keylines); `TypeScaleTest` guards the type floor from `WWTypeScale`.

## Decisions locked

- **Type stack: 01 — Module 7** (Michroma wordmark, M PLUS 1 headings/body, Departure Mono micro-labels, DSEG7 Classic totals), shared across all three themes. See `docs/design-notes.md`.
- **Colour and themes:** Mint Dial default, Deep Petrol and Rally Chrono selectable, follow-system maps light → Mint Dial and dark → Deep Petrol.
- **Assumptions unless told otherwise:** package/app id `com.supplerhino.whichwatch`; minimum Android 8.0 (API 26) as in the functional plan.
- **UX floor from the review (every screen, both boards and app):**
  - Type: body/lede/list ≥14px (14–15sp in app); every label, meta, LCD strip and register caption ≥10px (10–11sp); nothing below 10sp in the app. Use `WWType` / `WWTypeScale` only.
  - Layout: min-heights, not fixed heights, on tiles/rows; all app content scrolls so Summary or empty states never clip; ranking names wrap with type stacked underneath; Collection filter chips wrap to show every type.
  - Touch: ≥44px on boards, ≥48dp in app for icon buttons, theme options, CTAs; chips/periods/rows ≥44dp with visible focus/pressed states.
  - Non-text contrast ≥3:1: card, tile, search, chip, period and panel outlines (`WWColors.cardEdge` / `panelBorder`, solid Deep Petrol on Mint/Rally, opaque pale-mint-over-petrol `#77AAA7` on Deep Petrol); selected tiles keep a ≥3:1 outline (`selectedEdge`).
  - Markers: `WatchBezel`/`WatchStatus` with a mandatory ≥3:1 keyline (`markEdge`, `markEdgeOnSelected`, `markEdgeOnPlumPanel`), contentDescription ("Top bezel marker: worn recently"), and the status repeated as text on watch detail. `MarkerKey` explains all four states wherever no watches are visible (Today/Settings empty states); miniature bezels are decorative to TalkBack.
  - Copy/meta: wear register scope is "This week · N worn"; board headings one `h1` per board, `h2` in phones, `h3` sections; viewport + description meta on boards.

Everything else in the functional plan is locked.

## Phase 0 — Project scaffold

- [x] Create `WhichWatch` Gradle project from the UpperCask template (wrapper, version catalog, `.gitignore`, `local.properties` excluded).
- [x] `AndroidManifest.xml` with launcher activity, `allowBackup=false`, no INTERNET, data extraction rules; permissions are limited to `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` and `SCHEDULE_EXACT_ALARM` (with an inexact fallback when exact alarms are not permitted).
- [x] Compose theme skeleton with three theme token sets: `MintDial` (default), `DeepPetrol`, `RallyChrono`; `resolveAppTheme` maps Follow system to Mint Dial (light) and Deep Petrol (dark). `PaletteContrastTest` asserts AA text pairs, 3:1 card/panel edges and marker keylines, plus theme-specific LCD/register/stats/danger pairs.
- [x] Bundle chosen fonts (Latin-subset by `tools/slice_fonts.py` to keep the APK small) and wire `Type.kt` + `WWTypeScale`; `TypeScaleTest` asserts the 14sp/10sp floor.
- [x] Theme toggle in Settings (Mint Dial / Deep Petrol / Rally Chrono / Follow system) persisted in `Settings.theme`; temporary Phase 0 switcher removed from the Today shell.
- [x] UX review fixes applied to the three concept boards and the Phase 0 scaffold: type floors, scrollable content/min-heights, 44–48dp targets, ≥3:1 edges, mandatory marker keyline with SVG clipping, accessible bezel labels, 2×2 marker key on Today empty state, all eight filter chips wrapping, stacked ranking rows, "This week" register, board heading/meta semantics.
- [x] Shared status parts in place: `WatchStatus` (precedence + labels), `WatchBezel` (full/compact, keyline, keyline on selected/sell, TalkBack description) and `MarkerKey`, with contrast/type tests green.
- [x] Done when: app builds debug APK, launches to an empty Today screen, and manifest/package check confirms no INTERNET permission. Verified on emulator in Mint Dial, Deep Petrol and Rally Chrono (27 Dec 2026).

## Phase 1 — Data model and storage

- [x] `Watch`: id (UUID), name, type, custom type for Other, brand, model/reference, nickname, movement caliber, case size, acquired date, dateAdded, notes, cover photo id, removed flag, removedAt, createdAt/updatedAt. Cost/price and service fields deliberately absent.
- [x] `Photo`: id, watchId, original filename, focal `x`/`y` (0..1), zoom (1..8), cached thumbnail filename.
- [x] `WearDay`: composite key (`watchId`, local date as ISO `yyyy-MM-dd`), loggedAt timestamp. One row per watch per calendar day; duplicates are dropped on load.
- [x] `Settings`: notification time (minutes from midnight, default 540 = 9:00), dustThresholdDays (30), sellThresholdMonths (6), theme (Mint Dial / Deep Petrol / Rally Chrono / Follow system), reminderEnabled, skippedReminderDate, schema version.
- [x] `LocalStore` + `BackupCodec`: atomic temp-file + move write, schema version field, migration hook, corruption fallback (keeps the unreadable file aside), validation and size limits.
- [x] Deleting a watch: default keeps `WearDay` rows and sets `removed=true`; with the tick box removes the watch and its wear rows and its photos/thumbnails.
- [x] Done when: round-trip unit tests pass for watches, wear-days, removed-watch history and settings; JSON schema versioned. (`BackupCodecTest`: 12 tests.)

## Phase 2 — Core rules (pure Kotlin, unit-tested first)

- [x] Local-date helpers in `data/Rules.kt`: today, week start Monday, month, calendar quarter, year, add/subtract months for the sell threshold (`java.time` is native on API 26, no desugaring).
- [x] `lastWorn(watch)` = latest wear date or null; `unwornDays(lastWorn, dateAdded, today)` = days since last wear, else days since `dateAdded` (never-worn watches count from date added, no grace period).
- [x] Period windows and rankings: wears per watch, share %, headline stats (total wears, distinct logged days, distinct active watches worn / collection size). Multiple watches per day supported; totals across watches may exceed logged days. Removed watches keep their wear history in totals and rankings.
- [x] Collecting dust: active watches with `unwornDays > dustThresholdDays` (`>` is tested: at 30 days no, at 31 days yes).
- [x] Should these be sold?: active watches with `unwornDays` over `sellThresholdMonths` calendar months from last wear/date added; `sellThresholdValid` validates the sell date is always later than the dust date across every month of a leap year.
- [x] Rotation insights: weekday pattern (all-time, wears per weekday and top watch per weekday), type mix (selected period by type), collection utilisation, all-time leaders.
- [x] Done when: unit tests cover never-worn watches entering dust, month-end/leap-year calendar month maths, Monday week start, quarter boundaries, removed watches in historical rankings, and empty-history states. (`RulesTest`: 13 tests; `CatalogTest`: 7 tests; `CropMathTest`: 5 tests; `ReminderPlannerTest`: 3 tests.)

## Phase 3 — Screens and navigation

Route map: Today (home) · Collection · Summary · Calendar history · Add/Edit watch · Watch detail · Photo focal editor · Settings · Backup preview.

- [x] **Shared watch parts:** `WatchStatus` (in `data/Models.kt`: position + colour mapping, precedence never worn > sell > dust > recently worn, spoken labels) + `WatchBezel` (round photo in a chapter ring with the triangle status marker fitted inside the rim, full and compact variants, mandatory keyline, TalkBack contentDescription), `WatchFace` (photo thumbnail or monogram disc inside the bezel), `MarkerKey` (2×2 accessible key, repeated on Today empty state and Settings), `WatchTile` (12dp rounded-square tile + LCD strip), `WatchCard`, `LcdBar` (14 skewed segments), `WearRegister` (7-day LCD strip), `StatusLine`.
- [x] **Today:** date line, "What are you wearing today?", scrollable content, 2-column grid of active watches as rounded-square modules (round bezel photo with the status triangle, name, LCD strip with type + last worn), multi-select with gold selected state and round tick badge on the bezel, single CTA "Log N watches" / "Log 1 watch" (disabled "Logged today" when unchanged), "Not today" skip. Already-logged state shows what is logged with an edit path. Tapping a tile toggles selection; tapping again deselects. Empty state shows the marker key and `+ Add your first watch` CTA.
- [x] **Collection (watch catalog):** header subtitle "N watches in your catalog" (singular for 1) + prominent primary `+ Add watch` button, search field ("Search your catalog"), type filter chips wrapping to show All plus all seven types with ≥44dp targets, 2-column photo cards on round bezels in rounded-square cards with ≥3:1 edges, sort menu (recently worn, most worn, name, date added), empty states for an empty catalog and for no matches.
- [x] **Watch detail:** hero bezel photo (tap opens the stored original in a full-screen pinch-zoom/drag viewer), specs, total wear-days, last worn / never worn line, status written as text, period wear counts, recent wear dates, edit, delete. Delete dialog has the unticked-by-default checkbox "Also delete its wear history (N wear-days)" and explains which choice keeps history.
- [x] **Summary:** scrollable content; Week / Month / Quarter / Year switcher (≥44dp) + prev/next arrows around the period label; stats panel (wears, logged days, watches worn of collection); 7-day LCD wear register labelled "This week · N worn"; Most worn ranking with compact bezels, names wrapping with type stacked underneath, 14-segment LCD bars and DSEG7 counts; Collecting dust list with compact bezels and day counts; Should these be sold? panel (plum/deep-petrol per theme) with compact bezels; rotation insights (weekday pattern for all 7 days, type mix, utilisation, all-time leaders); empty-period state ("No wears logged this month").
- [x] **Calendar history:** month grid with 52dp day cells marking logged days; open a day to add/remove watches or backfill (removed-watch history is kept and named); same active-watch picker as Today; future dates are blocked.
- [x] **Add/Edit watch:** required name and type (Quartz, Solar, Manual, Automatic, Spring Drive, Kinetic, Other with free-text type name), optional fields, date added defaulting to today and editable, cover photo via gallery picker or camera, skippable; square crop preview with drag/pinch/zoom slider.
- [x] **Settings:** notification time (time picker), dust threshold (days), sell threshold (months, validated against dust), appearance theme (4 options), Export/Import backup, about/privacy line ("No internet permission. Everything stays on this phone."), marker key.
- [x] **Empty states:** first-run Today points to Add watch and shows the marker key; Collection and Summary explain what will appear once a watch and wear exist.
- [~] Done when: every flow in `functional-plan.md` §1–§6 works by hand on a debug build in all three themes, at default and large font scale (1.3×+), with no clipped text, all controls ≥48dp, and TalkBack reading each bezel's status once. Verified by hand on the API 37 emulator for all flows in at least one theme, with Today/Collection/Summary/Settings/Detail/Form cross-checked in Mint Dial, Deep Petrol and Rally Chrono, and 1.3× font scale checked on Today and Summary. Still to do: exhaustive theme × flow × font-scale matrix and a TalkBack pass.

## Phase 4 — Photos and centring pipeline

- [x] `PhotoStore`: import original (copy into app-private `watch-photos/`), read EXIF orientation, never mutate the source; thumbnails live in `watch-thumbs/`.
- [x] Square crop editor (in the Add/Edit form): default centred; drag to move focal point, pinch or slider to zoom (1–4×); store focal `x`/`y` normalised and zoom; preview updates live with the same `squareCrop` maths the thumbnail uses (`data/CropMath.kt`).
- [x] `PhotoStore.renderThumbnail` (no separate `ThumbnailFactory` needed): renders a 512 px square JPEG thumbnail from the original + focal point + zoom + EXIF rotation; used by tiles, cards, calendar day picker, detail hero and the focal editor. `ensureThumbnail` regenerates a missing thumbnail lazily.
- [x] Regenerate thumbnail when focal point/zoom changes; delete original + thumbnail when a watch (with history) is deleted or when a photo is replaced.
- [~] Optional auto-proposal: the default focal point is the centre (0.5/0.5) and the user can drag/zoom. No separate `FocalPointProposer` abstraction or on-device saliency was added, since no spike showed it was worth the APK size.
- [x] Done when: a landscape photo was imported, its focal point and zoom changed, the thumbnail regenerated and the crop survived reopening the app; the restored original's MD5 matched the imported file byte-for-byte. Portrait/off-centre crops use the same tested `squareCrop` function.

## Phase 5 — Notifications and reminders

- [x] Reminder scheduler (`ReminderScheduler` + `ReminderAlarmReceiver` + `ReminderBootReceiver`): one-shot `AlarmManager` daily at the configured time; reschedules on boot, time set, timezone change, app update and whenever data/settings change. Uses exact alarms when permitted and falls back to inexact (`setAndAllowWhileIdle`) so the reminder still fires.
- [x] Suppress the notification when today already has at least one wear logged; "Not today" dismisses the reminder without logging a wear (skip state stored in `Settings.skippedReminderDate`).
- [x] Notification taps deep-link to the Today picker; plain copy ("What are you wearing today?"). Notification channel `daily_reminder` with title/body/icon/colour.
- [x] Request `POST_NOTIFICATIONS` on Android 13+ after the first watch is added, with a short plain explanation and a one-time "Not now" choice persisted in SharedPreferences.
- [~] Done when: with the clock moved forward on the emulator to just before 09:00 and no wear logged, the reminder was posted (verified in `dumpsys notification` and the notification shade); after logging a wear the alarm moved to the next day. Suppression by logged day and "Not today" are covered by `ReminderPlannerTest`. Still to verify by hand: tapping the notification opens Today, and denying the permission on a fresh install.

## Phase 6 — Home-screen widget

- [ ] Deferred for now. The widget code, resources and manifest receiver have been removed from the app and the concept boards no longer show a widget panel. Revisit after the core app is settled.

## Phase 7 — Backup and restore

- [x] Export: single `.wwbak.json` backup file containing an envelope (app id, format version, export date), library JSON, photo originals and thumbnails (base64 keyed by private file name), settings; written through `CreateDocument`.
- [x] Import: `OpenDocument`, validate app id/format version/schema, validate every photo's name and base64 size, sanitize ids/dates/limits, then show a preview (watches, removed count, wear-days, photos, date made) before replacing; cancel leaves data untouched.
- [x] Restore replaces the local library atomically; writes referenced photo files first, rolls back newly written files on failure, then cleans up unreferenced old files; `ensureThumbnail` regenerates missing thumbnails on display.
- [x] Done when: export → clear data → import on the emulator reproduced all three watches, wear history, photo files and settings (Rally Chrono theme restored); corrupt/wrong-app/newer-version/invalid-photo files are rejected with plain messages in `BackupCodecTest` (12 tests).

## Phase 8 — Launcher icon, polish and release checks

- [x] Adaptive launcher icon from the Mint Dial porcelain-dial emblem (foreground, background, monochrome for themed icons); in-app brand mark on every theme.
- [x] Type and spacing pass in all three themes; checked at 1.3× font scale (Today and Summary); dark theme contrast with `PaletteContrastTest` (5 tests including non-text 3:1 and new LCD/register/stats/danger pairs); `TypeScaleTest` (3 tests).
- [x] Copy pass for plain language; no sample data or placeholder strings shipped. Placeholders are prefixed "e.g." so they can't be mistaken for values.
- [x] Manifest permissions are only the intended ones (`POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, `SCHEDULE_EXACT_ALARM`); no INTERNET, no analytics/crash SDKs. `dumpsys package` check returned no INTERNET permission.
- [x] Release build: minify + shrink enabled, optional signing via env vars, `assembleRelease` produced `app-release-unsigned.apk` (1.77 MB) with R8 and the serialization keep rules.
- [~] Smoke test on an API 26 emulator and a modern device/emulator (notification, reboot, midnight rollover, backup/restore). Modern API 37 emulator: done for notification, backup/restore, photo import/crop, themes and font scale. Still to do: API 26 emulator, reboot receiver, actual TalkBack pass.

## Suggested build order

1. Phase 0 + 1 + 2 (foundation, data, rules with tests).
2. Phase 3 (Today, Collection, detail, Add/Edit, Summary, Calendar, Settings) with placeholder monogram tiles.
3. Phase 4 (photos, crop editor, thumbnails).
4. Phase 5 (reminders); Phase 6 (widget) is deferred.
5. Phase 7 (backup/restore).
6. Phase 8 (icon, polish, release checks).

Phases 5–7 are independent once Phases 1–3 exist; they can be reordered if a demo milestone is wanted earlier.
