package com.supplerhino.whichwatch

import com.supplerhino.whichwatch.notifications.ReminderPlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ReminderPlannerTest {

    @Test
    fun reminderOnlyFiresWhenEnabledWithWatchesAndNothingLogged() {
        assertTrue(ReminderPlanner.shouldRemindNow(true, true, false, false))
        assertFalse(ReminderPlanner.shouldRemindNow(false, true, false, false))
        assertFalse(ReminderPlanner.shouldRemindNow(true, false, false, false))
        assertFalse(ReminderPlanner.shouldRemindNow(true, true, true, false))
        assertFalse(ReminderPlanner.shouldRemindNow(true, true, false, true))
    }

    @Test
    fun nextTriggerIsTodayWhenTimeIsAheadAndTomorrowOtherwise() {
        val now = LocalDateTime.of(2026, 12, 27, 8, 0)
        val planToday = ReminderPlanner.planNext(
            now = now,
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = false,
            skippedToday = false,
            notificationMinutes = 9 * 60,
        )
        assertTrue(planToday.shouldRemindToday)
        assertEquals(LocalDateTime.of(2026, 12, 27, 9, 0), planToday.nextTrigger)

        val afterNine = ReminderPlanner.planNext(
            now = LocalDateTime.of(2026, 12, 27, 10, 0),
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = false,
            skippedToday = false,
            notificationMinutes = 9 * 60,
        )
        assertEquals(LocalDateTime.of(2026, 12, 28, 9, 0), afterNine.nextTrigger)

        val alreadyWorn = ReminderPlanner.planNext(
            now = now,
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = true,
            skippedToday = false,
            notificationMinutes = 9 * 60,
        )
        assertFalse(alreadyWorn.shouldRemindToday)
        assertEquals(LocalDateTime.of(2026, 12, 28, 9, 0), alreadyWorn.nextTrigger)

        val skipped = ReminderPlanner.planNext(
            now = now,
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = false,
            skippedToday = true,
            notificationMinutes = 9 * 60,
        )
        assertFalse(skipped.shouldRemindToday)
        assertEquals(LocalDateTime.of(2026, 12, 28, 9, 0), skipped.nextTrigger)
    }

    @Test
    fun minutesAreClampedToTheDay() {
        val midnight = ReminderPlanner.planNext(
            now = LocalDateTime.of(2026, 12, 27, 0, 0, 1),
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = false,
            skippedToday = false,
            notificationMinutes = 0,
        )
        assertEquals(LocalDateTime.of(2026, 12, 28, 0, 0), midnight.nextTrigger)

        val clamped = ReminderPlanner.planNext(
            now = LocalDateTime.of(2026, 12, 27, 0, 0),
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = false,
            skippedToday = false,
            notificationMinutes = 99999,
        )
        assertEquals(LocalDateTime.of(2026, 12, 27, 23, 59), clamped.nextTrigger)
    }
}
