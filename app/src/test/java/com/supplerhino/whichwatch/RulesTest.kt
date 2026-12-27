package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.PeriodType
import com.supplerhino.whichwatch.data.Settings
import com.supplerhino.whichwatch.data.Watch
import com.supplerhino.whichwatch.data.WatchStatus
import com.supplerhino.whichwatch.data.WatchType
import com.supplerhino.whichwatch.data.WearDay
import com.supplerhino.whichwatch.data.buildSummary
import com.supplerhino.whichwatch.data.isCollectingDust
import com.supplerhino.whichwatch.data.isSellPrompt
import com.supplerhino.whichwatch.data.lastWornLong
import com.supplerhino.whichwatch.data.lastWornShort
import com.supplerhino.whichwatch.data.monthCells
import com.supplerhino.whichwatch.data.periodRange
import com.supplerhino.whichwatch.data.sanitizeSettings
import com.supplerhino.whichwatch.data.sellThresholdValid
import com.supplerhino.whichwatch.data.statusFor
import com.supplerhino.whichwatch.data.unwornDays
import com.supplerhino.whichwatch.data.weekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class RulesTest {

    private fun watch(
        id: String,
        name: String,
        type: WatchType = WatchType.AUTOMATIC,
        dateAdded: String = "2026-01-01",
        removed: Boolean = false,
    ) = Watch(
        id = id,
        name = name,
        type = type,
        dateAdded = dateAdded,
        removed = removed,
        removedAt = if (removed) 1L else null,
        createdAt = 1L,
        updatedAt = 1L,
    )

    @Test
    fun weekStartsOnMonday() {
        // 27 Dec 2026 is a Sunday.
        assertEquals(LocalDate.of(2026, 12, 21), weekStart(LocalDate.of(2026, 12, 27)))
        assertEquals(LocalDate.of(2026, 12, 21), weekStart(LocalDate.of(2026, 12, 21)))
        val range = periodRange(PeriodType.WEEK, LocalDate.of(2026, 12, 27))
        assertEquals(LocalDate.of(2026, 12, 21), range.start)
        assertEquals(LocalDate.of(2026, 12, 28), range.endExclusive)
        assertEquals("21–27 Dec 2026", range.label())
        assertEquals(LocalDate.of(2026, 12, 14), range.shifted(-1).start)
        assertEquals(LocalDate.of(2026, 12, 28), range.shifted(1).start)
    }

    @Test
    fun monthQuarterAndYearRanges() {
        val dec = periodRange(PeriodType.MONTH, LocalDate.of(2026, 12, 27))
        assertEquals(LocalDate.of(2026, 12, 1), dec.start)
        assertEquals(LocalDate.of(2027, 1, 1), dec.endExclusive)
        assertEquals("December 2026", dec.label())
        assertEquals(LocalDate.of(2027, 1, 1), dec.shifted(1).start)
        assertEquals(LocalDate.of(2026, 11, 1), dec.shifted(-1).start)

        val q4 = periodRange(PeriodType.QUARTER, LocalDate.of(2026, 11, 3))
        assertEquals(LocalDate.of(2026, 10, 1), q4.start)
        assertEquals(LocalDate.of(2027, 1, 1), q4.endExclusive)
        assertEquals("Q4 2026", q4.label())

        val year = periodRange(PeriodType.YEAR, LocalDate.of(2026, 6, 15))
        assertEquals(LocalDate.of(2026, 1, 1), year.start)
        assertEquals(LocalDate.of(2027, 1, 1), year.endExclusive)
        assertEquals("2026", year.label())
    }

    @Test
    fun unwornDaysCountFromLastWearOrDateAdded() {
        val today = LocalDate.of(2026, 12, 27)
        assertEquals(0L, unwornDays(null, today, today))
        assertEquals(30L, unwornDays(null, LocalDate.of(2026, 11, 27), today))
        assertEquals(5L, unwornDays(LocalDate.of(2026, 12, 22), LocalDate.of(2020, 1, 1), today))
        // Future dates never produce a negative clock.
        assertEquals(0L, unwornDays(null, LocalDate.of(2026, 12, 30), today))
    }

    @Test
    fun dustThresholdIsStrictlyOverTheConfiguredDays() {
        val base = LocalDate.of(2026, 11, 1)
        assertFalse(isCollectingDust(base, base.plusDays(30), 30))
        assertTrue(isCollectingDust(base, base.plusDays(31), 30))
        assertFalse(isCollectingDust(base, base.plusDays(10), 30))
    }

    @Test
    fun sellThresholdUsesCalendarMonths() {
        // 31 Jan + 1 month clamps to 28 Feb (not a leap year); the prompt is strictly after.
        val base = LocalDate.of(2026, 1, 31)
        assertFalse(isSellPrompt(base, LocalDate.of(2026, 2, 28), 1))
        assertTrue(isSellPrompt(base, LocalDate.of(2026, 3, 1), 1))

        // Leap day + 12 months is 28 Feb of the next year.
        val leap = LocalDate.of(2024, 2, 29)
        assertFalse(isSellPrompt(leap, LocalDate.of(2025, 2, 28), 12))
        assertTrue(isSellPrompt(leap, LocalDate.of(2025, 3, 1), 12))
    }

    @Test
    fun sellThresholdMustBeLaterThanDustThreshold() {
        assertTrue(sellThresholdValid(30, 6))
        assertTrue(sellThresholdValid(30, 2))
        assertFalse(sellThresholdValid(30, 1))
        assertFalse(sellThresholdValid(365, 6))
        assertTrue(sellThresholdValid(365, 24))
        assertFalse(sellThresholdValid(0, 6))
        assertFalse(sellThresholdValid(30, 0))
        assertFalse(sellThresholdValid(999, 6))
    }

    @Test
    fun sanitizeSettingsRaisesSellAboveDustAndClamps() {
        val fixed = sanitizeSettings(Settings(dustThresholdDays = 30, sellThresholdMonths = 1, notificationMinutes = -10))
        assertEquals(30, fixed.dustThresholdDays)
        assertEquals(2, fixed.sellThresholdMonths)
        assertEquals(0, fixed.notificationMinutes)

        val clamped = sanitizeSettings(Settings(dustThresholdDays = 9999, sellThresholdMonths = 9999, notificationMinutes = 9999))
        assertEquals(365, clamped.dustThresholdDays)
        assertEquals(120, clamped.sellThresholdMonths)
        assertEquals(23 * 60 + 59, clamped.notificationMinutes)
    }

    @Test
    fun statusFollowsNeverWornThenSellThenDustThenWornRecently() {
        val today = LocalDate.of(2026, 12, 27)
        val settings = Settings(dustThresholdDays = 30, sellThresholdMonths = 6)
        val neverWorn = watch("never", "Never", dateAdded = "2020-01-01")
        val dataNever = AppData(watches = listOf(neverWorn), settings = settings)
        assertEquals(WatchStatus.NeverWorn, dataNever.statusFor(neverWorn, today))

        val worn = watch("w1", "Worn", dateAdded = "2020-01-01")
        val dataDust = AppData(
            watches = listOf(worn),
            wearDays = listOf(WearDay("w1", today.minusDays(45).toString())),
            settings = settings,
        )
        assertEquals(WatchStatus.CollectingDust, dataDust.statusFor(worn, today))

        val dataSell = AppData(
            watches = listOf(worn),
            wearDays = listOf(WearDay("w1", today.minusMonths(7).toString())),
            settings = settings,
        )
        assertEquals(WatchStatus.SellPrompt, dataSell.statusFor(worn, today))

        val dataRecent = AppData(
            watches = listOf(worn),
            wearDays = listOf(WearDay("w1", today.minusDays(3).toString())),
            settings = settings,
        )
        assertEquals(WatchStatus.WornRecently, dataRecent.statusFor(worn, today))

        // Precedence helper itself: never worn beats every other state.
        assertEquals(
            WatchStatus.NeverWorn,
            WatchStatus.resolve(neverWorn = true, sellPrompt = true, collectingDust = true, wornRecently = true),
        )
        assertEquals(
            WatchStatus.SellPrompt,
            WatchStatus.resolve(neverWorn = false, sellPrompt = true, collectingDust = true, wornRecently = true),
        )
        assertEquals(
            WatchStatus.CollectingDust,
            WatchStatus.resolve(neverWorn = false, sellPrompt = false, collectingDust = true, wornRecently = true),
        )
        assertEquals(
            WatchStatus.WornRecently,
            WatchStatus.resolve(neverWorn = false, sellPrompt = false, collectingDust = false, wornRecently = true),
        )
        assertNull(WatchStatus.resolve(false, false, false, false))
    }

    @Test
    fun periodSummaryCountsRankingAndRemovedHistory() {
        val today = LocalDate.of(2026, 12, 27)
        val watches = listOf(
            watch("seiko", "Seiko 5 Sports", WatchType.AUTOMATIC),
            watch("autavia", "Heuer Autavia", WatchType.AUTOMATIC),
            watch("vertex", "Vertex WWW", WatchType.MANUAL),
            watch("prx", "Tissot PRX", WatchType.QUARTZ, dateAdded = "2026-06-01"),
            watch("junghans", "Junghans Max Bill", WatchType.MANUAL, dateAdded = "2024-12-01"),
            watch("casio", "Casio A158W", WatchType.QUARTZ, dateAdded = "2025-01-01"),
            watch("gone", "Sold Watch", WatchType.QUARTZ, removed = true),
        )
        val wearDays = listOf(
            WearDay("seiko", "2026-12-01"), WearDay("seiko", "2026-12-02"), WearDay("seiko", "2026-12-03"),
            WearDay("seiko", "2026-12-05"), WearDay("seiko", "2026-12-10"), WearDay("seiko", "2026-12-11"),
            WearDay("seiko", "2026-12-12"),
            WearDay("autavia", "2026-12-02"), WearDay("autavia", "2026-12-03"),
            WearDay("autavia", "2026-12-04"), WearDay("autavia", "2026-12-06"),
            WearDay("vertex", "2026-12-01"), WearDay("vertex", "2026-12-02"),
            WearDay("gone", "2026-12-03"),
            WearDay("seiko", "2026-11-30"), // previous month, outside the range
        )
        val data = AppData(
            watches = watches,
            wearDays = wearDays,
            settings = Settings(dustThresholdDays = 30, sellThresholdMonths = 6),
        )
        val range = periodRange(PeriodType.MONTH, today)
        val summary = buildSummary(data, range, today)

        // 14 Dec wears (7+4+2+1) across 9 distinct days; 3 active watches worn of 6 active.
        assertEquals(14, summary.stats.totalWears)
        assertEquals(9, summary.stats.loggedDays)
        assertEquals(3, summary.stats.watchesWorn)
        assertEquals(6, summary.stats.collectionSize)

        assertEquals(listOf("seiko", "autavia", "vertex", "gone"), summary.ranking.map { it.watch.id })
        assertEquals(listOf(7, 4, 2, 1), summary.ranking.map { it.wears })
        assertEquals(listOf(50, 29, 14, 7), summary.ranking.map { it.sharePercent })
        assertTrue(summary.ranking[3].watch.removed)

        // Dust: never worn PRX (added 2026-06-01), Junghans, Casio are all past 30 days; removed watch is excluded.
        val dustIds = summary.dust.map { it.watch.id }.toSet()
        assertEquals(setOf("prx", "junghans", "casio"), dustIds)
        assertEquals(listOf("junghans", "casio", "prx"), summary.dust.map { it.watch.id })
        assertEquals(209L, summary.dust.first { it.watch.id == "prx" }.days) // 2026-06-01 -> 2026-12-27

        // Sell: PRX (added 2026-06-01, + 6 months = 2026-12-01) and older watches; removed watch excluded.
        assertEquals(listOf("junghans", "casio", "prx"), summary.sell.map { it.watch.id })
        assertTrue(summary.sell.none { it.watch.removed })

        // Current week register (Mon 21 - Sun 27 Dec): nothing logged this week.
        assertEquals(0, summary.registerCount)
        assertEquals(7, summary.register.size)
        assertTrue(summary.register.none { it.second })
    }

    @Test
    fun wearRegisterCountsDistinctDaysInTheCurrentWeek() {
        val today = LocalDate.of(2026, 12, 27) // Sunday
        val data = AppData(
            watches = listOf(watch("a", "A"), watch("b", "B")),
            wearDays = listOf(
                WearDay("a", "2026-12-21"), // Mon
                WearDay("a", "2026-12-23"), // Wed
                WearDay("b", "2026-12-23"), // Wed, same day
                WearDay("a", "2026-12-27"), // Sun
                WearDay("a", "2026-12-20"), // previous week
            ),
        )
        val summary = buildSummary(data, periodRange(PeriodType.MONTH, today), today)
        assertEquals(3, summary.registerCount)
        assertEquals(listOf(true, false, true, false, false, false, true), summary.register.map { it.second })
    }

    @Test
    fun weekdayPatternTypeMixAndAllTimeLeaders() {
        val today = LocalDate.of(2026, 12, 27)
        val watches = listOf(
            watch("auto", "A Automatic", WatchType.AUTOMATIC),
            watch("quartz", "B Quartz", WatchType.QUARTZ),
            watch("manual", "C Manual", WatchType.MANUAL),
        )
        val data = AppData(
            watches = watches,
            wearDays = listOf(
                WearDay("auto", "2026-12-07"), // Monday
                WearDay("auto", "2026-12-14"), // Monday
                WearDay("quartz", "2026-12-08"), // Tuesday
                WearDay("quartz", "2026-12-22"), // Tuesday (current week)
                WearDay("manual", "2026-12-02"), // Wednesday
            ),
        )
        val summary = buildSummary(data, periodRange(PeriodType.MONTH, today), today)
        val monday = summary.weekdays.first { it.day.value == 1 }
        assertEquals(2, monday.totalWears)
        assertEquals("auto", monday.topWatch?.id)
        assertEquals(2, monday.topWatchWears)

        val tuesday = summary.weekdays.first { it.day.value == 2 }
        assertEquals(2, tuesday.totalWears)
        assertEquals("quartz", tuesday.topWatch?.id)

        assertEquals(listOf("AUTOMATIC", "QUARTZ", "MANUAL"), summary.typeMix.map { it.label.uppercase() })
        assertEquals(listOf(2, 2, 1), summary.typeMix.map { it.count })
        assertEquals(listOf("auto", "quartz", "manual"), summary.allTimeLeaders.map { it.watch.id })
    }

    @Test
    fun monthCellsStartOnMondayAndFillSixWeeks() {
        val cells = monthCells(YearMonth.of(2026, 12))
        assertEquals(42, cells.size)
        // 1 Dec 2026 is a Tuesday, so one leading blank.
        assertNull(cells[0])
        assertEquals(LocalDate.of(2026, 12, 1), cells[1])
        assertEquals(LocalDate.of(2026, 12, 31), cells[31])
        assertNull(cells[32])
        assertEquals(31, cells.filterNotNull().size)
    }

    @Test
    fun shortAndLongLastWornLabels() {
        val today = LocalDate.of(2026, 12, 27)
        assertEquals("NEVER WORN", lastWornShort(null, today))
        assertEquals("TODAY", lastWornShort(today, today))
        assertEquals("2D AGO", lastWornShort(today.minusDays(2), today))
        assertEquals("Never worn · added today", lastWornLong(null, today, today))
        assertEquals("Never worn · added 3 days ago", lastWornLong(null, today.minusDays(3), today))
        assertEquals("Worn today", lastWornLong(today, null, today))
        assertEquals("Last worn yesterday", lastWornLong(today.minusDays(1), null, today))
        assertEquals("Last worn 5 days ago", lastWornLong(today.minusDays(5), null, today))
    }
}
