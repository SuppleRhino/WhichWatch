package com.supplerhino.whichwatch.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

/** Period switcher on the Summary screen. Weeks start on Monday. */
enum class PeriodType(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    QUARTER("Quarter"),
    YEAR("Year"),
}

data class PeriodRange(
    val type: PeriodType,
    /** Inclusive first day. */
    val start: LocalDate,
    /** Exclusive first day after the period. */
    val endExclusive: LocalDate,
) {
    operator fun contains(date: LocalDate): Boolean = !date.isBefore(start) && date.isBefore(endExclusive)
    val endInclusive: LocalDate get() = endExclusive.minusDays(1)

    fun shifted(steps: Int): PeriodRange {
        val anchor = when (type) {
            PeriodType.WEEK -> start.plusWeeks(steps.toLong())
            PeriodType.MONTH -> start.plusMonths(steps.toLong())
            PeriodType.QUARTER -> start.plusMonths(3L * steps)
            PeriodType.YEAR -> start.plusYears(steps.toLong())
        }
        return periodRange(type, anchor)
    }

    fun label(): String = when (type) {
        PeriodType.WEEK -> {
            val a = start
            val b = endInclusive
            if (a.year == b.year) {
                if (a.month == b.month) {
                    "${a.dayOfMonth}–${b.dayOfMonth} ${shortMonth(a)} ${b.year}"
                } else {
                    "${a.dayOfMonth} ${shortMonth(a)} – ${b.dayOfMonth} ${shortMonth(b)} ${b.year}"
                }
            } else {
                "${a.dayOfMonth} ${shortMonth(a)} ${a.year} – ${b.dayOfMonth} ${shortMonth(b)} ${b.year}"
            }
        }
        PeriodType.MONTH -> "${monthName(start.monthValue)} ${start.year}"
        PeriodType.QUARTER -> "Q${(start.monthValue - 1) / 3 + 1} ${start.year}"
        PeriodType.YEAR -> start.year.toString()
    }

    private fun shortMonth(d: LocalDate): String = MONTH_SHORT[d.monthValue - 1]
    private fun monthName(m: Int): String = MONTH_LONG[m - 1]
}

private val MONTH_SHORT = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private val MONTH_LONG = arrayOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

/** Monday of the week containing [date]. */
fun weekStart(date: LocalDate): LocalDate = date.minusDays((date.dayOfWeek.value - 1).toLong())

fun periodRange(type: PeriodType, anchor: LocalDate): PeriodRange = when (type) {
    PeriodType.WEEK -> {
        val start = weekStart(anchor)
        PeriodRange(type, start, start.plusDays(7))
    }
    PeriodType.MONTH -> {
        val start = anchor.withDayOfMonth(1)
        PeriodRange(type, start, start.plusMonths(1))
    }
    PeriodType.QUARTER -> {
        val startMonth = ((anchor.monthValue - 1) / 3) * 3 + 1
        val start = LocalDate.of(anchor.year, startMonth, 1)
        PeriodRange(type, start, start.plusMonths(3))
    }
    PeriodType.YEAR -> {
        val start = LocalDate.of(anchor.year, 1, 1)
        PeriodRange(type, start, start.plusYears(1))
    }
}

fun parseIsoDate(text: String?): LocalDate? {
    if (text.isNullOrBlank()) return null
    return try {
        LocalDate.parse(text.trim())
    } catch (_: Exception) {
        null
    }
}

// ---------------------------------------------------------------------------
// App data accessors
// ---------------------------------------------------------------------------

fun AppData.activeWatches(): List<Watch> = watches.filter { !it.removed }

fun AppData.watchById(id: String): Watch? = watches.firstOrNull { it.id == id }

fun AppData.photoFor(watch: Watch): Photo? =
    watch.coverPhotoId?.let { id -> photos.firstOrNull { it.id == id && it.watchId == watch.id } }

fun AppData.wearsOn(date: LocalDate): List<WearDay> {
    val iso = date.toString()
    return wearDays.filter { it.date == iso }
}

fun AppData.lastWornDate(watchId: String): LocalDate? =
    wearDays.asSequence()
        .filter { it.watchId == watchId }
        .mapNotNull { parseIsoDate(it.date) }
        .maxOrNull()

fun AppData.totalWearDays(watchId: String): Int = wearDays.count { it.watchId == watchId }

fun AppData.wearDates(watchId: String): List<LocalDate> =
    wearDays.filter { it.watchId == watchId }
        .mapNotNull { parseIsoDate(it.date) }
        .distinct()
        .sortedDescending()

/** Days since last wear, or since [Watch.dateAdded] for a never-worn watch. Never negative. */
fun unwornDays(lastWorn: LocalDate?, dateAdded: LocalDate, today: LocalDate): Long {
    val base = lastWorn ?: dateAdded
    return ChronoUnit.DAYS.between(base, today).coerceAtLeast(0)
}

fun AppData.unwornDaysFor(watch: Watch, today: LocalDate): Long {
    val added = parseIsoDate(watch.dateAdded) ?: today
    return unwornDays(lastWornDate(watch.id), added, today)
}

/** Days on the unworn clock: last wear, or date added when never worn. */
fun AppData.unwornBaseDate(watch: Watch): LocalDate? =
    lastWornDate(watch.id) ?: parseIsoDate(watch.dateAdded)

/** "Over 30 days" means strictly more than the threshold. */
fun isCollectingDust(base: LocalDate, today: LocalDate, thresholdDays: Int): Boolean =
    ChronoUnit.DAYS.between(base, today) > thresholdDays

/** Sell prompt fires once today is past [base] + N calendar months. */
fun isSellPrompt(base: LocalDate, today: LocalDate, thresholdMonths: Int): Boolean =
    today.isAfter(base.plusMonths(thresholdMonths.toLong()))

/**
 * The sell threshold must always resolve to a later date than the dust threshold.
 * Checked from every month start in a leap year so month lengths cannot invert it.
 */
fun sellThresholdValid(dustDays: Int, sellMonths: Int): Boolean {
    if (dustDays < MIN_DUST_THRESHOLD_DAYS || dustDays > MAX_DUST_THRESHOLD_DAYS) return false
    if (sellMonths < MIN_SELL_THRESHOLD_MONTHS || sellMonths > MAX_SELL_THRESHOLD_MONTHS) return false
    return (1..12).all { month ->
        val start = LocalDate.of(2024, month, 1)
        start.plusDays(dustDays.toLong()).isBefore(start.plusMonths(sellMonths.toLong()))
    }
}

/** Clamps settings to valid ranges. Raises the sell threshold until it is above the dust threshold. */
fun sanitizeSettings(settings: Settings): Settings {
    val dust = settings.dustThresholdDays.coerceIn(MIN_DUST_THRESHOLD_DAYS, MAX_DUST_THRESHOLD_DAYS)
    var sell = settings.sellThresholdMonths.coerceIn(MIN_SELL_THRESHOLD_MONTHS, MAX_SELL_THRESHOLD_MONTHS)
    while (sell <= MAX_SELL_THRESHOLD_MONTHS && !sellThresholdValid(dust, sell)) sell++
    val safeSell = if (sell > MAX_SELL_THRESHOLD_MONTHS) DEFAULT_SELL_THRESHOLD_MONTHS else sell
    return settings.copy(
        notificationMinutes = settings.notificationMinutes.coerceIn(0, 23 * 60 + 59),
        dustThresholdDays = dust,
        sellThresholdMonths = safeSell,
        skippedReminderDate = settings.skippedReminderDate?.takeIf { parseIsoDate(it) != null },
    )
}

/** Status marker for a watch. Never worn takes precedence over dust/sell. */
fun AppData.statusFor(watch: Watch, today: LocalDate): WatchStatus {
    val last = lastWornDate(watch.id)
    if (last == null) return WatchStatus.NeverWorn
    val s = settings
    return WatchStatus.resolve(
        neverWorn = false,
        sellPrompt = isSellPrompt(last, today, s.sellThresholdMonths),
        collectingDust = isCollectingDust(last, today, s.dustThresholdDays),
        wornRecently = true,
    ) ?: WatchStatus.WornRecently
}

// ---------------------------------------------------------------------------
// Labels
// ---------------------------------------------------------------------------

private val LONG_DATE = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.UK)
private val DAY_MONTH = DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK)

fun formatLongDate(date: LocalDate): String = date.format(LONG_DATE)
fun formatDayMonth(date: LocalDate): String = date.format(DAY_MONTH)

fun todayDateLine(today: LocalDate): String {
    val week = today.get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear())
    return "${today.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.UK))} · week $week".uppercase(Locale.UK)
}

/** Short LCD-strip text: TODAY, 2D AGO, NEVER WORN. */
fun lastWornShort(lastWorn: LocalDate?, today: LocalDate): String = when {
    lastWorn == null -> "NEVER WORN"
    lastWorn == today -> "TODAY"
    else -> "${ChronoUnit.DAYS.between(lastWorn, today)}D AGO"
}

fun lastWornLong(lastWorn: LocalDate?, dateAdded: LocalDate?, today: LocalDate): String {
    if (lastWorn == null) {
        val added = dateAdded ?: today
        val days = ChronoUnit.DAYS.between(added, today).coerceAtLeast(0)
        return when (days.toInt()) {
            0 -> "Never worn · added today"
            1 -> "Never worn · added yesterday"
            else -> "Never worn · added $days days ago"
        }
    }
    val days = ChronoUnit.DAYS.between(lastWorn, today)
    return when (days.toInt()) {
        0 -> "Worn today"
        1 -> "Last worn yesterday"
        else -> "Last worn $days days ago"
    }
}

fun elapsedDaysText(days: Long): String = if (days == 1L) "1 day" else "$days days"

fun plural(count: Int, one: String, many: String = "${one}s"): String = "$count ${if (count == 1) one else many}"

fun formatMinutes(minutes: Int): String {
    val safe = minutes.coerceIn(0, 23 * 60 + 59)
    return String.format(Locale.UK, "%02d:%02d", safe / 60, safe % 60)
}

// ---------------------------------------------------------------------------
// Summary calculations
// ---------------------------------------------------------------------------

data class WatchWearCount(
    val watch: Watch,
    val wears: Int,
    /** Whole-percent share of the period's wears. */
    val sharePercent: Int,
)

data class PeriodStats(
    val totalWears: Int,
    val loggedDays: Int,
    val watchesWorn: Int,
    val collectionSize: Int,
)

data class UnwornEntry(val watch: Watch, val days: Long)

data class TypeShare(val label: String, val count: Int, val sharePercent: Int)

data class WeekdayWear(
    val day: DayOfWeek,
    val totalWears: Int,
    val topWatch: Watch?,
    val topWatchWears: Int,
)

data class PeriodSummary(
    val range: PeriodRange,
    val stats: PeriodStats,
    val ranking: List<WatchWearCount>,
    val dust: List<UnwornEntry>,
    val sell: List<UnwornEntry>,
    /** Current week, Monday first: day -> was any watch worn that day. */
    val register: List<Pair<DayOfWeek, Boolean>>,
    val registerCount: Int,
    val typeMix: List<TypeShare>,
    val weekdays: List<WeekdayWear>,
    val allTimeLeaders: List<WatchWearCount>,
)

/**
 * Removed watches keep their history: their wear days still count in [totalWears]
 * and appear in [ranking] / [allTimeLeaders], but they are not part of the
 * active collection size or the active watches-worn figure.
 */
fun buildSummary(data: AppData, range: PeriodRange, today: LocalDate): PeriodSummary {
    val watchesById = data.watches.associateBy { it.id }
    val activeIds = data.watches.filter { !it.removed }.map { it.id }.toSet()
    val inPeriod = data.wearDays.filter { day -> parseIsoDate(day.date)?.let { it in range } == true }

    val totalWears = inPeriod.size
    val loggedDays = inPeriod.mapNotNull { parseIsoDate(it.date) }.distinct().size
    val wornActive = inPeriod.map { it.watchId }.filter { it in activeIds }.distinct().size

    val countsByWatch = inPeriod.groupingBy { it.watchId }.eachCount()
    val ranking = countsByWatch.entries
        .mapNotNull { (id, count) ->
            val watch = watchesById[id] ?: return@mapNotNull null
            WatchWearCount(
                watch = watch,
                wears = count,
                sharePercent = if (totalWears == 0) 0 else (count * 100.0 / totalWears).roundToInt(),
            )
        }
        .sortedWith(compareByDescending<WatchWearCount> { it.wears }.thenBy { it.watch.name.lowercase() }.thenBy { it.watch.id })

    val unwornEntries = data.watches.filter { !it.removed }.map { watch ->
        UnwornEntry(watch, data.unwornDaysFor(watch, today))
    }
    val dust = unwornEntries
        .filter { entry ->
            val base = data.unwornBaseDate(entry.watch) ?: return@filter false
            isCollectingDust(base, today, data.settings.dustThresholdDays)
        }
        .sortedWith(compareByDescending<UnwornEntry> { it.days }.thenBy { it.watch.name.lowercase() })
    val sell = unwornEntries
        .filter { entry ->
            val base = data.unwornBaseDate(entry.watch) ?: return@filter false
            isSellPrompt(base, today, data.settings.sellThresholdMonths)
        }
        .sortedWith(compareByDescending<UnwornEntry> { it.days }.thenBy { it.watch.name.lowercase() })

    val weekStart = weekStart(today)
    val weekDates = (0L..6L).map { weekStart.plusDays(it) }
    val loggedIsoDates = data.wearDays.map { it.date }.toSet()
    val register = weekDates.map { date -> date.dayOfWeek to (date.toString() in loggedIsoDates) }
    val registerCount = register.count { it.second }

    val typeMix = inPeriod
        .mapNotNull { watchesById[it.watchId] }
        .groupingBy { it.typeLabel }
        .eachCount()
        .map { (label, count) ->
            TypeShare(label, count, if (totalWears == 0) 0 else (count * 100.0 / totalWears).roundToInt())
        }
        .sortedWith(compareByDescending<TypeShare> { it.count }.thenBy { it.label.lowercase() })

    val weekdays = DayOfWeek.entries
        .sortedBy { it.value } // Monday first
        .map { day ->
            val onDay = data.wearDays.filter { parseIsoDate(it.date)?.dayOfWeek == day }
            val top = onDay.groupingBy { it.watchId }.eachCount().entries
                .mapNotNull { (id, count) -> watchesById[id]?.let { it to count } }
                .sortedWith(compareByDescending<Pair<Watch, Int>> { it.second }.thenBy { it.first.name.lowercase() })
                .firstOrNull()
            WeekdayWear(day, onDay.size, top?.first, top?.second ?: 0)
        }

    val allTimeTotal = data.wearDays.size
    val allTimeLeaders = data.wearDays.groupingBy { it.watchId }.eachCount().entries
        .mapNotNull { (id, count) ->
            val watch = watchesById[id] ?: return@mapNotNull null
            WatchWearCount(
                watch = watch,
                wears = count,
                sharePercent = if (allTimeTotal == 0) 0 else (count * 100.0 / allTimeTotal).roundToInt(),
            )
        }
        .sortedWith(compareByDescending<WatchWearCount> { it.wears }.thenBy { it.watch.name.lowercase() }.thenBy { it.watch.id })

    return PeriodSummary(
        range = range,
        stats = PeriodStats(
            totalWears = totalWears,
            loggedDays = loggedDays,
            watchesWorn = wornActive,
            collectionSize = activeIds.size,
        ),
        ranking = ranking,
        dust = dust,
        sell = sell,
        register = register,
        registerCount = registerCount,
        typeMix = typeMix,
        weekdays = weekdays,
        allTimeLeaders = allTimeLeaders,
    )
}

/** Days in a month laid out for the Calendar screen: leading nulls for days before Monday. */
fun monthCells(month: YearMonth): List<LocalDate?> {
    val first = month.atDay(1)
    val leading = first.dayOfWeek.value - 1
    val days = month.lengthOfMonth()
    val cells = ArrayList<LocalDate?>(42)
    repeat(leading) { cells.add(null) }
    for (day in 1..days) cells.add(month.atDay(day))
    while (cells.size % 7 != 0) cells.add(null)
    // Keep six rows so the month grid does not jump height between months.
    while (cells.size < 42) cells.add(null)
    return cells.take(42)
}
