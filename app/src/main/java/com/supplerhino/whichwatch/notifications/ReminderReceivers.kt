package com.supplerhino.whichwatch.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.supplerhino.whichwatch.data.LocalStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Fires at the scheduled reminder time, notifies if today still needs it, then reschedules. */
class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReminderScheduler.ACTION_REMINDER) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val data = LocalStore(context).load().data
                val today = LocalDate.now()
                if (ReminderScheduler.shouldRemindToday(data, today)) {
                    ReminderScheduler.showReminder(context)
                }
                ReminderScheduler.schedule(context, data)
            } finally {
                pending.finish()
            }
        }
    }
}

/** Reschedules the daily reminder after reboot, clock or timezone changes and app updates. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in HANDLED) return
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val data = LocalStore(context).load().data
                ReminderScheduler.schedule(context, data)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private val HANDLED = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
