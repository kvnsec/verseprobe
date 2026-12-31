package com.example.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.BibleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class VerseUpdateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = BibleRepository.getInstance(appContext)
                repo.ensureInitialized()
                val prefs = repo.prefs.getSnapshot()

                when (action) {
                    VerseScheduler.ACTION_SCHEDULED_VERSE_UPDATE -> {
                        val updatedVerse = repo.advanceOnScheduleIfShuffle()
                        val freshPrefs = repo.prefs.getSnapshot()
                        if (updatedVerse != null) {
                            WidgetUpdater.updateVerseOnlyOnAllWidgets(appContext, updatedVerse, freshPrefs)
                        }
                        VerseScheduler.scheduleNext(appContext, freshPrefs.refreshInterval, freshPrefs.mode)
                    }
                    VerseScheduler.ACTION_REFRESH_NOW -> {
                        val updatedVerse = repo.showNextRandomVerse()
                        val freshPrefs = repo.prefs.getSnapshot()
                        if (updatedVerse != null) {
                            WidgetUpdater.updateVerseOnlyOnAllWidgets(appContext, updatedVerse, freshPrefs)
                        }
                        VerseScheduler.scheduleNext(appContext, freshPrefs.refreshInterval, freshPrefs.mode)
                    }
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    -> {
                        val currentVerse = repo.getCurrentVerse()
                        if (currentVerse != null) {
                            WidgetUpdater.updateAllVerseWidgetsFull(appContext, currentVerse, prefs)
                        }
                        VerseScheduler.scheduleNext(appContext, prefs.refreshInterval, prefs.mode)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
