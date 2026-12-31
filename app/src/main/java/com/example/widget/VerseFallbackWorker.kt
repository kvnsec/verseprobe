package com.example.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.BibleRepository
import com.example.data.RefreshInterval
import com.example.data.VerseMode

/**
 * Backup worker executed by WorkManager in case Samsung One UI Doze or battery optimization
 * suppresses an AlarmManager wakeup. Only rotates the verse if the scheduled boundary was missed.
 */
class VerseFallbackWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val repo = BibleRepository.getInstance(applicationContext)
            repo.ensureInitialized()
            val prefs = repo.prefs.getSnapshot()
            if (prefs.mode == VerseMode.SHUFFLE) {
                val now = System.currentTimeMillis()
                val scheduledMissed = prefs.nextTriggerMillis in 1..now
                val staleBackup = now - prefs.lastUpdatedMillis >= maxAllowedStalenessMs(prefs.refreshInterval)
                if (scheduledMissed || staleBackup) {
                    val nextVerse = repo.advanceOnScheduleIfShuffle()
                    if (nextVerse != null) {
                        WidgetUpdater.updateVerseOnlyOnAllWidgets(applicationContext, nextVerse, prefs)
                    }
                    VerseScheduler.scheduleNext(applicationContext, prefs.refreshInterval, prefs.mode)
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    private fun maxAllowedStalenessMs(interval: RefreshInterval): Long = when (interval) {
        RefreshInterval.HOURLY -> 65L * 60_000L
        RefreshInterval.EVERY_6_HOURS -> 6L * 60L * 60_000L + 5L * 60_000L
        RefreshInterval.EVERY_12_HOURS -> 12L * 60L * 60_000L + 5L * 60_000L
        RefreshInterval.MIDNIGHT -> 25L * 60L * 60_000L
    }
}
