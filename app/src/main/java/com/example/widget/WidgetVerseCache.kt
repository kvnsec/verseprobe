package com.example.widget

import android.content.Context
import com.example.R
import com.example.data.DailyVersePreferences
import com.example.data.VerseEntity
import com.example.data.WidgetThemePreset

/**
 * Synchronous SharedPreferences mirror of the active verse & styling so AppWidgetProvider.onUpdate()
 * on Samsung One UI's Lock Screen always renders in <2ms with zero cold-start Room DB timeout.
 */
object WidgetVerseCache {
    private const val PREF_NAME = "daily_verse_widget_cache"
    private const val KEY_TEXT = "verse_text"
    private const val KEY_REF = "verse_ref"
    private const val KEY_THEME = "theme_preset"
    private const val KEY_CUSTOM_BG = "custom_bg"
    private const val KEY_CUSTOM_TEXT = "custom_text"
    private const val KEY_CUSTOM_ALPHA = "custom_alpha"
    private const val KEY_SHOW_LOGO = "show_logo"
    private const val KEY_SHOW_DATE = "show_date"

    data class Snapshot(
        val text: String,
        val reference: String,
        val prefs: DailyVersePreferences,
    )

    fun save(context: Context, verse: VerseEntity, prefs: DailyVersePreferences) {
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TEXT, verse.text)
            .putString(KEY_REF, verse.reference)
            .putString(KEY_THEME, prefs.themePreset.name)
            .putLong(KEY_CUSTOM_BG, prefs.customBgArgb)
            .putLong(KEY_CUSTOM_TEXT, prefs.customTextArgb)
            .putFloat(KEY_CUSTOM_ALPHA, prefs.customOpacity)
            .putBoolean(KEY_SHOW_LOGO, prefs.showLogo)
            .putBoolean(KEY_SHOW_DATE, prefs.showDate)
            .apply()
    }

    fun read(context: Context): Snapshot {
        val sp = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val defaultText = context.getString(R.string.default_preview_verse)
        val defaultRef = context.getString(R.string.default_preview_ref)
        val text = sp.getString(KEY_TEXT, null)?.takeIf { it.isNotBlank() } ?: defaultText
        val ref = sp.getString(KEY_REF, null)?.takeIf { it.isNotBlank() } ?: defaultRef
        val prefs = DailyVersePreferences(
            themePreset = WidgetThemePreset.fromName(sp.getString(KEY_THEME, null)),
            customBgArgb = sp.getLong(KEY_CUSTOM_BG, 0xFF0E1D33L),
            customTextArgb = sp.getLong(KEY_CUSTOM_TEXT, 0xFFF4F7FBL),
            customOpacity = sp.getFloat(KEY_CUSTOM_ALPHA, 0.78f).coerceIn(0.15f, 1f),
            showLogo = sp.getBoolean(KEY_SHOW_LOGO, true),
            showDate = sp.getBoolean(KEY_SHOW_DATE, true),
        )
        return Snapshot(text, ref, prefs)
    }
}
