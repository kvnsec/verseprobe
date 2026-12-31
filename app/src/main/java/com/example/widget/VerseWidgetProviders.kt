package com.example.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.widget.RemoteViews
import com.example.data.BibleRepository
import com.example.data.DailyVersePreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

open class VerseLockWidgetProvider : AppWidgetProvider() {

    protected open fun buildViews(
        context: Context,
        appWidgetId: Int,
        verseText: String,
        reference: String,
        prefs: DailyVersePreferences,
    ): RemoteViews = WidgetUpdater.buildLockWidgetViews(context, verseText, reference, prefs)

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        // 1. Render instantaneously from synchronous cache (<2ms) so Samsung One UI never times out
        //    or shows "Couldn't add widget." even before the app has ever been opened.
        val cached = WidgetVerseCache.read(context)
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(
                id,
                buildViews(context, id, cached.text, cached.reference, cached.prefs),
            )
        }

        // 2. Sync live Room/DataStore state & ensure exact alarm schedule in the background
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = BibleRepository.getInstance(appContext)
                val prefs = repo.prefs.getSnapshot()
                val verse = repo.getCurrentVerse()
                if (verse != null) {
                    WidgetVerseCache.save(appContext, verse, prefs)
                    for (id in appWidgetIds) {
                        val views = buildViews(appContext, id, verse.text, verse.reference, prefs)
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
                VerseScheduler.scheduleNext(appContext, prefs.refreshInterval, prefs.mode)
            } catch (_: Exception) {
                // Keep the already-rendered cached/default widget visible
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }

    override fun onEnabled(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val prefs = BibleRepository.getInstance(appContext).prefs.getSnapshot()
            VerseScheduler.scheduleNext(appContext, prefs.refreshInterval, prefs.mode)
        }
    }
}

/** Samsung One UI Lock Screen version of the verse widget: white on transparent. */
class VerseBriefWidgetProvider : VerseLockWidgetProvider() {
    override fun buildViews(
        context: Context,
        appWidgetId: Int,
        verseText: String,
        reference: String,
        prefs: DailyVersePreferences,
    ): RemoteViews = WidgetUpdater.buildBriefWidgetViews(context, appWidgetId, verseText, reference, prefs)
}

class VerseHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val cached = WidgetVerseCache.read(context)
        val instantViews = WidgetUpdater.buildHomeWidgetViews(
            context = context,
            verseText = cached.text,
            reference = cached.reference,
            prefs = cached.prefs,
        )
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, instantViews)
        }

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = BibleRepository.getInstance(appContext)
                val prefs = repo.prefs.getSnapshot()
                val verse = repo.getCurrentVerse()
                if (verse != null) {
                    WidgetVerseCache.save(appContext, verse, prefs)
                    val views = WidgetUpdater.buildHomeWidgetViews(
                        appContext,
                        verse.text,
                        verse.reference,
                        prefs,
                    )
                    for (id in appWidgetIds) {
                        appWidgetManager.updateAppWidget(id, views)
                    }
                }
                VerseScheduler.scheduleNext(appContext, prefs.refreshInterval, prefs.mode)
            } catch (_: Exception) {
                // Keep cached/default widget visible
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        onUpdate(context, appWidgetManager, intArrayOf(appWidgetId))
    }
}
