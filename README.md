# WhichWatch

WhichWatch is a local-only Android app for keeping a catalog of the watches you own and logging what you actually wear each day. It helps you spot the watches that have been sitting in the box and the ones that are due for a rethink.

Everything stays on the phone. The app has no internet permission, no account and no cloud sync.

Version 0.1.0 · Android 8.0 (API 26) and up.

## What it does

- **Catalog**: add each watch with a name and type (Quartz, Solar, Manual, Automatic, Spring Drive, Kinetic or Other), plus optional brand, model, nickname, movement caliber, case size, acquired date, notes and one cover photo.
- **Today**: tap one or more watches to log what you are wearing today. Multiple wears per day are supported, since plenty of people swap watches during the day.
- **Collection**: search, filter by type and sort your catalog (recently worn, most worn, name, date added). Each card shows the watch photo or a monogram.
- **Summary**: Week, Month, Quarter or Year totals, a 7-day wear register, a "Most worn" ranking with LCD bars, a "Collecting dust" list, a "Should these be sold?" prompt and rotation insights (weekday pattern, type mix, utilisation, all-time leaders).
- **Calendar**: a month view with dots on logged days. Tap a day to add or remove watches, or to backfill a missed day.
- **Watch detail**: specs, total wear-days, period counts, recent wear dates, edit and delete. Deleting a watch keeps its history by default and asks before removing it.
- **Bezel markers**: every watch carries a triangle on its bezel that shows its state by position and colour: top = worn recently, left = collecting dust, bottom = sell prompt, right = never worn. The order of precedence is never worn, sell prompt, collecting dust, worn recently.
- **Reminder**: a daily notification at 9:00 AM (adjustable in Settings), skipped if you already logged a watch or tapped "Not today".
- **Backup and restore**: export your watches, wear history, photos and settings into one file with the system file picker, and restore it after a preview of what is inside.
- **Themes**: Mint Dial (default), Deep Petrol, Rally Chrono, or Follow system (Mint Dial in light mode, Deep Petrol in dark mode).

## How to use it

1. Open the app and tap **Add your first watch**.
2. Each day, open **Today**, tap the watch (or watches) you are wearing and press **Log N watches**.
3. Check **Summary** or **Calendar** whenever you want to see the pattern.
4. If a reminder gets in the way, tap **Not today** on Today, or change the time or turn it off in **Settings**.

### Status markers

Each bezel has a triangle. Its position and colour both tell the same story:

| Marker | Meaning |
| --- | --- |
| Top, Sea Green | Worn recently |
| Left, Gold | Collecting dust (over 30 days by default) |
| Bottom, Plum | Sell prompt (over 6 calendar months by default) |
| Right, Black | Never worn |

A watch that has never been worn always shows the never-worn marker, even if it is also old enough to count as dust or a sell prompt.

### Thresholds

The defaults are 30 days for Collecting dust and 6 calendar months for Should these be sold?. Both can be changed in Settings. The sell threshold must resolve to a later date than the dust threshold.

## Privacy

- No `INTERNET` permission.
- Android cloud backup and device-to-device transfer are disabled.
- Photos are stored in the app's private storage. Originals are never modified; square thumbnails are generated separately.
- Backups are files you create and choose yourself through the system file picker.

## Building

```
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Release builds are minified. Signing keys are supplied through environment variables (`WHICHWATCH_KEYSTORE`, `WHICHWATCH_KEYSTORE_PASSWORD`, `WHICHWATCH_KEY_ALIAS`, `WHICHWATCH_KEY_PASSWORD`). Without them, `assembleRelease` still produces an unsigned APK for local inspection.

## Project docs

- `docs/functional-plan.md` — v1 behaviour and scope.
- `docs/design-notes.md` — palette, type system, screen language and readability floors.
- `docs/build-plan.md` — phased build plan and status.
- `docs/project-status.md` — current state and decisions log.
- `docs/concepts/` — the three theme concept boards and their source files.
