package com.supplerhino.whichwatch.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.supplerhino.whichwatch.MainActivity
import com.supplerhino.whichwatch.R
import com.supplerhino.whichwatch.data.AppData
import com.supplerhino.whichwatch.data.activeWatches
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

object ReminderScheduler {

    const val ACTION_REMINDER = "com.supplerhino.whichwatch.action.REMINDER"
    const val CHANNEL_ID = "daily_reminder"
    const val NOTIFICATION_ID = 1001
    private const val ALARM_REQUEST_CODE = 2001

    fun hasActiveWatches(data: AppData): Boolean = data.activeWatches().isNotEmpty()

    fun shouldRemindToday(data: AppData, today: LocalDate): Boolean = ReminderPlanner.shouldRemindNow(
        reminderEnabled = data.settings.reminderEnabled,
        hasActiveWatches = hasActiveWatches(data),
        hasWearToday = data.wearDays.any { it.date == today.toString() },
        skippedToday = data.settings.skippedReminderDate == today.toString(),
    )

    /** Schedules the next reminder. Cancels when reminders are off or there are no watches. */
    fun schedule(context: Context, data: AppData, now: LocalDateTime = LocalDateTime.now()) {
        val active = hasActiveWatches(data)
        if (!data.settings.reminderEnabled || !active) {
            cancel(context)
            return
        }
        val today = now.toLocalDate()
        val plan = ReminderPlanner.planNext(
            now = now,
            reminderEnabled = true,
            hasActiveWatches = true,
            hasWearToday = data.wearDays.any { it.date == today.toString() },
            skippedToday = data.settings.skippedReminderDate == today.toString(),
            notificationMinutes = data.settings.notificationMinutes,
        )
        val triggerAt = plan.nextTrigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_REMINDER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
                return
            } catch (_: SecurityException) {
                // Exact-alarm access was revoked between the check and the call; fall through.
            }
        }
        // Without the exact-alarm grant the reminder may arrive a little late, but it still fires.
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_REMINDER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.cancel(pending)
        pending.cancel()
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily reminder",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "One question a day at your chosen time: what are you wearing today?"
        }
        manager.createNotificationChannel(channel)
    }

    // Permission is checked in canPostNotifications (POST_NOTIFICATIONS on API 33+ and
    // the system-wide notifications toggle), which lint cannot follow across functions.
    @SuppressLint("MissingPermission")
    fun showReminder(context: Context) {
        if (!canPostNotifications(context)) return
        ensureChannel(context)
        val open = Intent(context, MainActivity::class.java).apply {
            // Land on Today even if the app was open on another screen.
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("What are you wearing today?")
            .setContentText("Log today's watch, or tap Not today to skip. Everything stays on this phone.")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Log today's watch, or tap Not today to skip. Everything stays on this phone."),
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setColor(ContextCompat.getColor(context, R.color.whichwatch_background))
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun dismissNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
