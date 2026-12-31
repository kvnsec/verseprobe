package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dailyVerseStore: DataStore<Preferences> by preferencesDataStore(
    name = "daily_verse_prefs"
)

enum class VerseMode(val label: String) {
    SHUFFLE("Shuffle"),
    PIN("Pin"),
}

enum class RefreshInterval(val label: String, val key: String) {
    HOURLY("Every hour", "hourly"),
    EVERY_6_HOURS("Every 6 hours", "every_6_hours"),
    EVERY_12_HOURS("Every 12 hours", "every_12_hours"),
    MIDNIGHT("Every day at midnight", "midnight");

    companion object {
        fun fromKey(key: String?): RefreshInterval =
            entries.firstOrNull { it.key == key } ?: MIDNIGHT
    }
}

enum class WidgetThemePreset(val label: String) {
    MIDNIGHT("Midnight"),
    BLACK("Black"),
    PAPER("Paper"),
    CUSTOM("Custom");

    companion object {
        fun fromName(name: String?): WidgetThemePreset =
            entries.firstOrNull { it.name == name } ?: MIDNIGHT
    }
}

enum class WallpaperOption(val label: String) {
    NONE("Navy"),
    BLUE("Sky Mist"),
    NIGHT("Starlit Lake"),
    DAWN("Mountain Dawn"),
    CUSTOM_URI("Photo");

    companion object {
        fun fromName(name: String?): WallpaperOption =
            entries.firstOrNull { it.name == name } ?: BLUE
    }
}

data class DailyVersePreferences(
    val mode: VerseMode = VerseMode.SHUFFLE,
    val refreshInterval: RefreshInterval = RefreshInterval.MIDNIGHT,
    val themePreset: WidgetThemePreset = WidgetThemePreset.MIDNIGHT,
    val customBgArgb: Long = 0xFF0E1D33L,
    val customTextArgb: Long = 0xFFF4F7FBL,
    val customOpacity: Float = 0.78f,
    val showLogo: Boolean = true,
    val showDate: Boolean = true,
    val currentVerseId: Int = -1,
    val pinnedVerseId: Int = -1,
    val deckCursor: Int = 0,
    val deckCycleCount: Int = 1,
    val lastDeckLastVerseId: Int = -1,
    val lastUpdatedMillis: Long = 0L,
    val nextTriggerMillis: Long = 0L,
    val wallpaperOption: WallpaperOption = WallpaperOption.BLUE,
    val customWallpaperPath: String = "",
    val bibleSourceLabel: String = "NIV (66 books)",
    val homePreviewPage: Int = 0,
)

class PreferencesManager(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("verse_mode")
        val INTERVAL = stringPreferencesKey("refresh_interval")
        val THEME = stringPreferencesKey("theme_preset")
        val CUSTOM_BG = longPreferencesKey("custom_bg_argb")
        val CUSTOM_TEXT = longPreferencesKey("custom_text_argb")
        val CUSTOM_OPACITY = floatPreferencesKey("custom_opacity")
        val SHOW_LOGO = booleanPreferencesKey("show_logo")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val CURRENT_VERSE_ID = intPreferencesKey("current_verse_id")
        val PINNED_VERSE_ID = intPreferencesKey("pinned_verse_id")
        val DECK_CURSOR = intPreferencesKey("deck_cursor")
        val DECK_CYCLE_COUNT = intPreferencesKey("deck_cycle_count")
        val LAST_DECK_LAST_ID = intPreferencesKey("last_deck_last_verse_id")
        val LAST_UPDATED = longPreferencesKey("last_updated_millis")
        val NEXT_TRIGGER = longPreferencesKey("next_trigger_millis")
        val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val BIBLE_SOURCE_LABEL = stringPreferencesKey("bible_source_label")
        val HOME_PREVIEW_PAGE = intPreferencesKey("home_preview_page")
    }

    val preferencesFlow: Flow<DailyVersePreferences> = context.dailyVerseStore.data.map { p ->
        DailyVersePreferences(
            mode = runCatching { VerseMode.valueOf(p[Keys.MODE] ?: VerseMode.SHUFFLE.name) }
                .getOrDefault(VerseMode.SHUFFLE),
            refreshInterval = RefreshInterval.fromKey(p[Keys.INTERVAL]),
            themePreset = WidgetThemePreset.fromName(p[Keys.THEME]),
            customBgArgb = p[Keys.CUSTOM_BG] ?: 0xFF0E1D33L,
            customTextArgb = p[Keys.CUSTOM_TEXT] ?: 0xFFF4F7FBL,
            customOpacity = (p[Keys.CUSTOM_OPACITY] ?: 0.78f).coerceIn(0.15f, 1f),
            showLogo = p[Keys.SHOW_LOGO] ?: true,
            showDate = p[Keys.SHOW_DATE] ?: true,
            currentVerseId = p[Keys.CURRENT_VERSE_ID] ?: -1,
            pinnedVerseId = p[Keys.PINNED_VERSE_ID] ?: -1,
            deckCursor = p[Keys.DECK_CURSOR] ?: 0,
            deckCycleCount = p[Keys.DECK_CYCLE_COUNT] ?: 1,
            lastDeckLastVerseId = p[Keys.LAST_DECK_LAST_ID] ?: -1,
            lastUpdatedMillis = p[Keys.LAST_UPDATED] ?: 0L,
            nextTriggerMillis = p[Keys.NEXT_TRIGGER] ?: 0L,
            wallpaperOption = WallpaperOption.fromName(p[Keys.WALLPAPER_OPTION]),
            customWallpaperPath = p[Keys.CUSTOM_WALLPAPER_PATH] ?: "",
            bibleSourceLabel = p[Keys.BIBLE_SOURCE_LABEL] ?: "NIV (66 books)",
            homePreviewPage = (p[Keys.HOME_PREVIEW_PAGE] ?: 0).coerceIn(0, 2),
        )
    }

    suspend fun getSnapshot(): DailyVersePreferences = preferencesFlow.first()

    suspend fun setMode(mode: VerseMode) = context.dailyVerseStore.edit { it[Keys.MODE] = mode.name }

    suspend fun setRefreshInterval(interval: RefreshInterval) =
        context.dailyVerseStore.edit { it[Keys.INTERVAL] = interval.key }

    suspend fun setThemePreset(preset: WidgetThemePreset) =
        context.dailyVerseStore.edit { it[Keys.THEME] = preset.name }

    suspend fun setCustomTheme(bgArgb: Long, textArgb: Long, opacity: Float) =
        context.dailyVerseStore.edit {
            it[Keys.THEME] = WidgetThemePreset.CUSTOM.name
            it[Keys.CUSTOM_BG] = bgArgb
            it[Keys.CUSTOM_TEXT] = textArgb
            it[Keys.CUSTOM_OPACITY] = opacity.coerceIn(0.15f, 1f)
        }

    suspend fun setShowLogo(show: Boolean) =
        context.dailyVerseStore.edit { it[Keys.SHOW_LOGO] = show }

    suspend fun setShowDate(show: Boolean) =
        context.dailyVerseStore.edit { it[Keys.SHOW_DATE] = show }

    suspend fun setCurrentVerse(verseId: Int, updatedMillis: Long = System.currentTimeMillis()) =
        context.dailyVerseStore.edit {
            it[Keys.CURRENT_VERSE_ID] = verseId
            it[Keys.LAST_UPDATED] = updatedMillis
        }

    suspend fun setPinnedVerse(verseId: Int) = context.dailyVerseStore.edit {
        it[Keys.MODE] = VerseMode.PIN.name
        it[Keys.PINNED_VERSE_ID] = verseId
        it[Keys.CURRENT_VERSE_ID] = verseId
        it[Keys.LAST_UPDATED] = System.currentTimeMillis()
    }

    suspend fun updateDeckState(cursor: Int, cycleCount: Int? = null, lastVerseId: Int? = null) =
        context.dailyVerseStore.edit {
            it[Keys.DECK_CURSOR] = cursor
            if (cycleCount != null) it[Keys.DECK_CYCLE_COUNT] = cycleCount
            if (lastVerseId != null) it[Keys.LAST_DECK_LAST_ID] = lastVerseId
        }

    suspend fun setNextTriggerMillis(millis: Long) =
        context.dailyVerseStore.edit { it[Keys.NEXT_TRIGGER] = millis }

    suspend fun setWallpaper(option: WallpaperOption, customPath: String? = null) =
        context.dailyVerseStore.edit {
            it[Keys.WALLPAPER_OPTION] = option.name
            if (customPath != null) it[Keys.CUSTOM_WALLPAPER_PATH] = customPath
        }

    suspend fun setBibleSourceLabel(label: String) =
        context.dailyVerseStore.edit { it[Keys.BIBLE_SOURCE_LABEL] = label }

    suspend fun setHomePreviewPage(page: Int) =
        context.dailyVerseStore.edit { it[Keys.HOME_PREVIEW_PAGE] = page.coerceIn(0, 2) }
}
