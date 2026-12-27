# WhichWatch — v1 functional plan

WhichWatch is a local-only Android app for logging the watches you own and tracking which ones you actually wear. No account, no cloud, no `INTERNET` permission. Android 8.0+ baseline, matching UpperCask.

## Core terms

- **Wear-day** — a watch worn on a calendar day. Each watch counts at most once per day; a day can hold any number of different watches, so totals across watches can exceed the number of days.
- **Date added** — set to today when a watch is added, editable afterwards. It is the start of the clock for a watch that has never been worn.
- **Unworn clock** — days since last wear; for a never-worn watch, days since date added.

## 1. Collection

- Add a watch: **name** and **type** required. Types: Quartz, Solar, Manual, Automatic, Spring Drive, Kinetic, Other (free text).
- Optional fields: brand, model/reference, nickname, movement caliber, case size, acquired date, notes.
- Date added defaults to today, editable.
- One cover photo: take or choose from gallery, prompted during add, skippable with a placeholder.
- Collection is the watch catalog: every watch you own, worn or not. The screen is a photo grid of the catalog with search, sort (recently worn, most worn, name, date added) and filter by type, plus a prominent **+ Add watch** action in the header and in the empty state.
- Watch detail: hero photo, specs, total wear-days, last worn, days since last worn ("Never worn · added N days ago"), wear counts for this week/month/quarter/year, list of recent wear dates.

## 2. Photo centering

- A photo is saved through a square crop frame, centred by default. Drag to position, pinch to zoom.
- The original image is never modified. The focal point and zoom are stored as normalised values on the photo.
- On save, a cached square thumbnail is generated from the focal point. Lists, cards, the calendar picker, summary and the detail hero all crop from it; tapping the photo opens the full original, zoomable.
- Auto-proposal: an on-device pass proposes a focal point when the photo is added; the user can adjust or ignore it. Falls back to centre. Runs offline and is isolated so it can be dropped if the model cost isn't worth it.
- Editing the focal point later regenerates the cached thumbnail from the original.

## 3. Daily wear logging

- Multiple watches per day is core: the picker lets the user select one or several watches for today.
- 9:00 AM local notification (time adjustable in Settings) deep-links into the picker. Copy to be finalised at design ("What are you wearing today?" / "What's on your wrist today?").
- "Not today" skips today's reminder and logs nothing.
- No notification if today already has a wear logged.
- Calendar history view: change or remove any day's watches, backfill missed days.
- Notification permission (Android 13+) requested after the first watch is added with a plain explanation. Reminder rescheduled after reboot or clock/timezone change.

## 4. Summary page

- Period switcher: Week / Month / Quarter / Year, calendar-based, opens on the current period, previous/next arrows.
- Usage breakdown: ranked watches with wear count, bar and share %, headline stats (wears, logged days, distinct watches worn).
- **Collecting Dust** — unworn clock over the dust threshold (default 30 days), sorted longest first with the day count.
- **Should these be sold?** — unworn clock over the sell threshold (default 6 calendar months).
- **Rotation insights**
  - Weekday pattern (all-time): wears per weekday and the watch reached for most on each weekday, with the sample shown.
  - Type mix (selected period): share of wear-days by watch type.
  - Collection utilisation (selected period): distinct watches worn against collection size.
  - All-time leaders: top watches overall alongside the period ranking.

## 5. Deleting a watch

- Confirmation dialog with a tick box: **"Also delete its wear history (N wear-days)"**, unticked by default.
- Unticked: the watch leaves the collection, picker, Dust and Sell lists; its wear-days stay in rankings for the periods they happened, shown under its name and photo. It cannot be logged again.
- Ticked: wear history is deleted too and it disappears from past rankings.

## 6. Settings

- Notification time (default 9:00 AM).
- Collecting Dust threshold in days (default 30).
- Should these be sold? threshold in months (default 6), validated to stay above the dust threshold.
- Appearance: Mint Dial (default), Deep Petrol, Rally Chrono, or Follow system (Mint Dial on light, Deep Petrol on dark).
- Backup and restore.

## 7. Backup and restore

- Export the whole library to a single file the user picks: watches (including removed watches whose history was kept), wear history, photos with focal points and thumbnails, thresholds and settings.
- Import validates the file first and previews what will be restored before replacing anything.

## 8. Home screen widget

- Not included in this build for now.

## Rules

- Day = local calendar date at time of logging; the day flips at local midnight.
- Unworn clock = last wear date, or date added if never worn. No grace period: a never-worn watch enters Collecting Dust after 30 unworn days by default.
- Logged days only; a day with nothing logged has no wears and does not penalise any watch.
- Week starts Monday; quarters are calendar quarters (Q1 Jan–Mar); year is the calendar year.
- Removing a watch does not remove the fact it was worn unless the tick box is used.

## Accessibility and UX floor

- Text pairs meet WCAG AA (4.5:1); non-text outlines (cards, tiles, search, chips, periods, panels) and the bezel marker keyline meet 3:1 against the surfaces they sit on.
- Status is never conveyed by colour alone: each watch's bezel marker uses position (top/left/bottom/right) and colour, has an accessible label, and watch detail repeats the status as text. A 2×2 marker key is shown on each board's brand panel and in the app's Today/Settings empty states.
- Touch targets are at least 48dp (44dp minimum on dense chip/period rows), body text is at least 14sp and labels at least 10sp; content scrolls so large font scales never clip. The Summary wear register uses the label "This week" because weeks start Monday.

## Not in v1

Home-screen widget (deferred for now), cost / price fields and cost per wear, watch status (in service / sold), multiple photos per watch and galleries, service tracking, timekeeping log, wishlist, accounts, cloud sync.
