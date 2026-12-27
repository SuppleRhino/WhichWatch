package com.supplerhino.whichwatch.notifications

import java.time.LocalDateTime

data class ReminderPlan(
    val shouldRemindToday: Boolean,
    val nextTrigger: LocalDateTime,
)

/**
 * Pure scheduling decisions for the daily reminder. The alarm is one-shot and
 * rescheduled each time it fires, so the rules stay in one testable place.
 */
object ReminderPlanner {

    fun shouldRemindNow(
        reminderEnabled: Boolean,
        hasActiveWatches: Boolean,
        hasWearToday: Boolean,
        skippedToday: Boolean,
    ): Boolean = reminderEnabled && hasActiveWatches && !hasWearToday && !skippedToday

    /**
     * Next fire time: today at the configured time when it is still ahead and today
     * still needs a reminder, otherwise tomorrow at the configured time.
     */
    fun planNext(
        now: LocalDateTime,
        reminderEnabled: Boolean,
        hasActiveWatches: Boolean,
        hasWearToday: Boolean,
        skippedToday: Boolean,
        notificationMinutes: Int,
    ): ReminderPlan {
        val minutes = notificationMinutes.coerceIn(0, 23 * 60 + 59)
        val todayAt = now.toLocalDate().atTime(minutes / 60, minutes % 60)
        val shouldToday = shouldRemindNow(reminderEnabled, hasActiveWatches, hasWearToday, skippedToday)
        val next = if (shouldToday && todayAt.isAfter(now)) todayAt else todayAt.plusDays(1)
        return ReminderPlan(shouldRemindToday = shouldToday, nextTrigger = next)
    }
}
