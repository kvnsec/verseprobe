package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.BibleRepository
import com.example.data.RefreshInterval
import com.example.data.VerseMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.TimeUnit

object VerseScheduler {

    const val ACTION_SCHEDULED_VERSE_UPDATE = "com.example.action.SCHEDULED_VERSE_UPDATE"
    const val ACTION_REFRESH_NOW = "com.example.action.REFRESH_VERSE_NOW"
    private const val ALARM_REQUEST_CODE = 31600
    private const val FALLBACK_WORK_NAME = "daily_verse_fallback_refresh"

    fun computeNextTriggerMillis(
        interval: RefreshInterval,
        nowMillis: Long = System.currentTimeMillis(),
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        when (interval) {
            RefreshInterval.HOURLY -> {
                cal.set(Calendar.MINUTE, 0)
                cal.add(Calendar.HOUR_OF_DAY, 1)
            }
            RefreshInterval.EVERY_6_HOURS -> {
                val currentHour = cal.get(Calendar.HOUR_OF_DAY)
                val nextBucket = ((currentHour / 6) + 1) * 6
                cal.set(Calendar.MINUTE, 0)
                if (nextBucket >= 24) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    cal.set(Calendar.HOUR_OF_DAY, nextBucket - 24)
                } else {
                    cal.set(Calendar.HOUR_OF_DAY, nextBucket)
                }
            }
            RefreshInterval.EVERY_12_HOURS -> {
                val currentHour = cal.get(Calendar.HOUR_OF_DAY)
                cal.set(Calendar.MINUTE, 0)
                if (currentHour < 12) {
                    cal.set(Calendar.HOUR_OF_DAY, 12)
                } else {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    cal.set(Calendar.HOUR_OF_DAY, 0)
                }
            }
            RefreshInterval.MIDNIGHT -> {
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            am?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun scheduleNext(context: Context, interval: RefreshInterval, mode: VerseMode) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildAlarmPendingIntent(appContext)

        if (mode == VerseMode.PIN) {
            alarmManager.cancel(pendingIntent)
            WorkManager.getInstance(appContext).cancelUniqueWork(FALLBACK_WORK_NAME)
            CoroutineScope(Dispatchers.IO).launch {
                BibleRepository.getInstance(appContext).prefs.setNextTriggerMillis(0L)
            }
            return
        }

        val triggerAt = computeNextTriggerMillis(interval)

        try {
            if (canScheduleExactAlarms(appContext)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            } else {
                // Graceful fallback when SCHEDULE_EXACT_ALARM isn't granted on Android 12+
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent,
            )
        }

        CoroutineScope(Dispatchers.IO).launch {
            BibleRepository.getInstance(appContext).prefs.setNextTriggerMillis(triggerAt)
        }

        // WorkManager safety net to defeat aggressive OEM Doze / Samsung sleeping app throttling
        val fallbackIntervalHours = when (interval) {
            RefreshInterval.HOURLY -> 1L
            RefreshInterval.EVERY_6_HOURS -> 6L
            RefreshInterval.EVERY_12_HOURS -> 12L
            RefreshInterval.MIDNIGHT -> 12L
        }
        val workRequest = PeriodicWorkRequestBuilder<VerseFallbackWorker>(
            fallbackIntervalHours,
            TimeUnit.HOURS,
        ).build()

        WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
            FALLBACK_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            workRequest,
        )
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, VerseUpdateReceiver::class.java).apply {
            action = ACTION_SCHEDULED_VERSE_UPDATE
        }
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
