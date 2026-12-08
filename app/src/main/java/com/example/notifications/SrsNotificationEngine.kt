package com.example.notifications

import android.Manifest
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
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.KitabSrsEntity
import com.example.data.local.QuranParaEntity
import com.example.data.model.DueSrsAlert
import com.example.data.repository.TrackerRepository
import com.example.domain.SimpleDate
import com.example.domain.SprintCalendarEngine
import com.example.domain.toBengali
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

data class ScheduledSrsSummary(
    val upcomingDatesCount: Int,
    val nextDueDate: SimpleDate?
)

object SrsNotificationEngine {

    const val CHANNEL_ID = "srs_13721_reminders"
    const val ACTION_SRS_ALARM = "com.example.action.SRS_13721_ALARM"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val EXTRA_TARGET_DATE_ISO = "extra_target_date_iso"

    private const val NOTIFICATION_ID_DUE = 13721
    private const val MAX_SCHEDULED_ALARMS = 14
    private const val BASE_REQUEST_CODE = 13700

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "১-৩-৭-২১ রিভিশন রিমাইন্ডার",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "কুরআন পারা ও কিতাবের +১, +৩, +৭, +২১ দিনের রিভিশন নোটিফিকেশন"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Collects all unique upcoming 1-3-7-21 due dates from both Quran Paras and Kitab SRS topics.
     */
    fun computeUpcomingDueDates(
        paras: List<QuranParaEntity>,
        kitabItems: List<KitabSrsEntity>,
        fromDate: SimpleDate = SimpleDate.today()
    ): List<SimpleDate> {
        val uniqueDates = sortedSetOf<SimpleDate>()

        for (para in paras) {
            if (!para.initialCompleted) continue
            val base = para.initialDateIso?.let { SimpleDate.parseIso(it) } ?: continue
            if (!para.rev1Done) uniqueDates.add(base.plusDays(1))
            if (!para.rev3Done) uniqueDates.add(base.plusDays(3))
            if (!para.rev7Done) uniqueDates.add(base.plusDays(7))
            if (!para.rev21Done) uniqueDates.add(base.plusDays(21))
        }

        for (item in kitabItems) {
            val base = SimpleDate.parseIso(item.completedDateIso) ?: continue
            if (!item.rev1Done) uniqueDates.add(base.plusDays(1))
            if (!item.rev3Done) uniqueDates.add(base.plusDays(3))
            if (!item.rev7Done) uniqueDates.add(base.plusDays(7))
            if (!item.rev21Done) uniqueDates.add(base.plusDays(21))
        }

        return uniqueDates.filter { it >= fromDate }
    }

    fun summarizeSchedule(
        paras: List<QuranParaEntity>,
        kitabItems: List<KitabSrsEntity>,
        fromDate: SimpleDate = SimpleDate.today()
    ): ScheduledSrsSummary {
        val upcoming = computeUpcomingDueDates(paras, kitabItems, fromDate)
        return ScheduledSrsSummary(
            upcomingDatesCount = upcoming.size,
            nextDueDate = upcoming.firstOrNull()
        )
    }

    /**
     * Synchronizes Android AlarmManager alarms with the Room 1-3-7-21 revision database.
     * Uses standard setAndAllowWhileIdle (no restricted SCHEDULE_EXACT_ALARM permission needed).
     */
    suspend fun syncAlarmsFromDatabase(context: Context) = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext)
        val db = AppDatabase.getInstance(appContext)
        val prefs = db.appPrefDao().getAllOnce().associate { it.key to it.value }
        val enabled = prefs[TrackerRepository.PREF_SRS_NOTIF_ENABLED] == "true"
        val hour = prefs[TrackerRepository.PREF_SRS_NOTIF_HOUR]?.toIntOrNull() ?: 6
        val minute = prefs[TrackerRepository.PREF_SRS_NOTIF_MINUTE]?.toIntOrNull() ?: 0

        cancelAllScheduledAlarms(appContext)
        if (!enabled) return@withContext

        val paras = db.quranParaDao().getAllOnce()
        val kitabItems = db.kitabSrsDao().getAllOnce()
        val today = SimpleDate.today()
        val nowMillis = System.currentTimeMillis()

        val candidateDates = computeUpcomingDueDates(paras, kitabItems, today)
            .take(MAX_SCHEDULED_ALARMS)
            .toMutableList()

        // Ensure at least tomorrow's check-in is scheduled if nothing is queued yet
        if (candidateDates.isEmpty()) {
            candidateDates.add(today.plusDays(1))
        }

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        candidateDates.forEachIndexed { idx, date ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, date.year)
                set(Calendar.MONTH, date.month - 1)
                set(Calendar.DAY_OF_MONTH, date.day)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerAt = cal.timeInMillis
            if (triggerAt > nowMillis) {
                val pending = buildAlarmPendingIntent(
                    context = appContext,
                    requestCode = BASE_REQUEST_CODE + idx,
                    targetDateIso = date.toIsoString()
                )
                runCatching {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pending
                    )
                }
            }
        }
    }

    fun cancelAllScheduledAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (i in 0 until MAX_SCHEDULED_ALARMS) {
            val pending = buildAlarmPendingIntent(context, BASE_REQUEST_CODE + i, null)
            alarmManager.cancel(pending)
        }
    }

    /**
     * Checks due 1-3-7-21 revision topics from Room for [referenceDate] and posts a rich Bengali notification.
     * Returns number of due items posted (or -1 if permission is missing).
     */
    suspend fun postDueNotification(
        context: Context,
        referenceDate: SimpleDate = SimpleDate.today(),
        notifyEvenIfEmpty: Boolean = false
    ): Int = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        ensureNotificationChannel(appContext)
        if (!hasNotificationPermission(appContext)) return@withContext -1

        val db = AppDatabase.getInstance(appContext)
        val subjects = db.subjectDao().getAllOnce().associate { it.id to it.nameBn }
        val paras = db.quranParaDao().getAllOnce()
        val kitabItems = db.kitabSrsDao().getAllOnce()

        val dueAlerts = SprintCalendarEngine.computeDueSrsAlerts(
            paras = paras,
            kitabItems = kitabItems,
            subjectNameMap = subjects,
            referenceDate = referenceDate
        )

        if (dueAlerts.isEmpty() && !notifyEvenIfEmpty) {
            return@withContext 0
        }

        val openIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, "quran_srs")
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            NOTIFICATION_ID_DUE,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (dueAlerts.isEmpty()) {
            "১-৩-৭-২১ রিমাইন্ডার চালু আছে"
        } else {
            "আজ ${dueAlerts.size.toBengali()}টি ১-৩-৭-২১ রিভিশন বাকি!"
        }

        val bodySummary = if (dueAlerts.isEmpty()) {
            "${referenceDate.formatBengaliShort()} তারিখে কোনো ডিউ রিভিশন নেই। নতুন পারা বা টপিক যোগ করলে +১, +৩, +৭, +২১ দিনে অ্যালার্ট আসবে।"
        } else {
            dueAlerts.take(2).joinToString(" • ") { it.titleBn }
        }

        val builder = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_art)
            .setContentTitle(title)
            .setContentText(bodySummary)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (dueAlerts.isNotEmpty()) {
            val inbox = NotificationCompat.InboxStyle()
                .setBigContentTitle(title)
            dueAlerts.take(6).forEach { alert ->
                val tag = if (alert is DueSrsAlert.QuranAlert) "কুরআন" else "কিতাব"
                inbox.addLine("[$tag] ${alert.titleBn}")
            }
            if (dueAlerts.size > 6) {
                inbox.setSummaryText("+ আরও ${(dueAlerts.size - 6).toBengali()}টি রিভিশন")
            }
            builder.setStyle(inbox)
        }

        runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID_DUE, builder.build())
        }

        dueAlerts.size
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        requestCode: Int,
        targetDateIso: String?
    ): PendingIntent {
        val intent = Intent(context, SrsReminderReceiver::class.java).apply {
            action = ACTION_SRS_ALARM
            if (targetDateIso != null) {
                putExtra(EXTRA_TARGET_DATE_ISO, targetDateIso)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
