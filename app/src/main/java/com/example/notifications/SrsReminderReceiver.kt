package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.domain.SimpleDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SrsReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    Intent.ACTION_BOOT_COMPLETED -> {
                        SrsNotificationEngine.syncAlarmsFromDatabase(appContext)
                    }

                    SrsNotificationEngine.ACTION_SRS_ALARM -> {
                        val targetDate = intent.getStringExtra(SrsNotificationEngine.EXTRA_TARGET_DATE_ISO)
                            ?.let { SimpleDate.parseIso(it) }
                            ?: SimpleDate.today()
                        SrsNotificationEngine.postDueNotification(
                            context = appContext,
                            referenceDate = targetDate,
                            notifyEvenIfEmpty = false
                        )
                        // Re-sync remaining upcoming 1-3-7-21 alarms
                        SrsNotificationEngine.syncAlarmsFromDatabase(appContext)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
