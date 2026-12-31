package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.PowerManager
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BibleRepository
import com.example.data.BookSummary
import com.example.data.DailyVersePreferences
import com.example.data.RefreshInterval
import com.example.data.VerseEntity
import com.example.data.VerseMode
import com.example.data.WallpaperOption
import com.example.data.WidgetThemePreset
import com.example.widget.VerseScheduler
import com.example.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class StudioTab(val label: String) {
    LOCK_SCREEN("Lock Screen"),
    HOME_SCREEN("Home Screen"),
}

data class DailyVerseUiState(
    val isInitializing: Boolean = true,
    val isImporting: Boolean = false,
    val statusBanner: String = "Preparing offline Bible...",
    val activeTab: StudioTab = StudioTab.LOCK_SCREEN,
    val prefs: DailyVersePreferences = DailyVersePreferences(),
    val currentVerse: VerseEntity? = null,
    val verseCount: Int = 0,
    val bookCount: Int = 0,
    val recentCount: Int = 0,
    val books: List<BookSummary> = emptyList(),
    val exactAlarmGranted: Boolean = true,
    val batteryUnrestricted: Boolean = false,
    val snackbarMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = BibleRepository.getInstance(application)
    private val _uiState = MutableStateFlow(DailyVerseUiState())
    val uiState: StateFlow<DailyVerseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initialVerse = repo.ensureInitialized { msg ->
                _uiState.update { it.copy(statusBanner = msg) }
            }
            val snapshot = repo.prefs.getSnapshot()
            if (initialVerse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), initialVerse, snapshot)
            }
            VerseScheduler.scheduleNext(getApplication(), snapshot.refreshInterval, snapshot.mode)
            refreshSystemStatus()
            _uiState.update {
                it.copy(
                    isInitializing = false,
                    currentVerse = initialVerse,
                    statusBanner = "",
                )
            }
        }

        // Observe Room + DataStore reactively
        viewModelScope.launch {
            combine(
                repo.preferencesFlow,
                repo.verseCountFlow,
                repo.bookCountFlow,
                repo.recentCountFlow,
                repo.booksFlow,
            ) { prefs, verseCount, bookCount, recentCount, books ->
                Triple(prefs, Triple(verseCount, bookCount, recentCount), books)
            }.collect { (prefs, counts, books) ->
                val verse = repo.getCurrentVerse()
                _uiState.update { state ->
                    state.copy(
                        prefs = prefs,
                        verseCount = counts.first,
                        bookCount = counts.second,
                        recentCount = counts.third,
                        books = books,
                        currentVerse = verse ?: state.currentVerse,
                    )
                }
            }
        }
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        val pm = ctx.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val unrestricted = pm?.isIgnoringBatteryOptimizations(ctx.packageName) == true
        val exactAllowed = VerseScheduler.canScheduleExactAlarms(ctx)
        _uiState.update {
            it.copy(exactAlarmGranted = exactAllowed, batteryUnrestricted = unrestricted)
        }
    }

    fun selectTab(tab: StudioTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectMode(mode: VerseMode) {
        viewModelScope.launch {
            val verse = repo.setMode(mode)
            val prefs = repo.prefs.getSnapshot()
            if (verse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
            }
            VerseScheduler.scheduleNext(getApplication(), prefs.refreshInterval, mode)
            _uiState.update {
                it.copy(
                    currentVerse = verse ?: it.currentVerse,
                    snackbarMessage = if (mode == VerseMode.PIN) {
                        "Pinned mode active — auto-rotation paused"
                    } else {
                        "Shuffle mode active — non-repeating rotation scheduled"
                    },
                )
            }
        }
    }

    fun selectInterval(interval: RefreshInterval) {
        viewModelScope.launch {
            repo.prefs.setRefreshInterval(interval)
            val prefs = repo.prefs.getSnapshot()
            VerseScheduler.scheduleNext(getApplication(), interval, prefs.mode)
            _uiState.update {
                it.copy(snackbarMessage = "Scheduled: ${interval.label}")
            }
        }
    }

    fun showAnotherVerse() {
        viewModelScope.launch {
            val next = repo.showNextRandomVerse() ?: return@launch
            val prefs = repo.prefs.getSnapshot()
            WidgetUpdater.updateVerseOnlyOnAllWidgets(getApplication(), next, prefs)
            _uiState.update { it.copy(currentVerse = next) }
        }
    }

    fun pinVerse(verse: VerseEntity) {
        viewModelScope.launch {
            val pinned = repo.pinVerse(verse.id) ?: return@launch
            val prefs = repo.prefs.getSnapshot()
            WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), pinned, prefs)
            VerseScheduler.scheduleNext(getApplication(), prefs.refreshInterval, VerseMode.PIN)
            _uiState.update {
                it.copy(
                    currentVerse = pinned,
                    snackbarMessage = "Pinned ${pinned.reference}",
                )
            }
        }
    }

    fun selectThemePreset(preset: WidgetThemePreset) {
        viewModelScope.launch {
            repo.prefs.setThemePreset(preset)
            val prefs = repo.prefs.getSnapshot()
            val verse = repo.getCurrentVerse()
            if (verse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
            }
        }
    }

    fun updateCustomTheme(bgArgb: Long, textArgb: Long, opacity: Float) {
        viewModelScope.launch {
            repo.prefs.setCustomTheme(bgArgb, textArgb, opacity)
            val prefs = repo.prefs.getSnapshot()
            val verse = repo.getCurrentVerse()
            if (verse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
            }
        }
    }

    fun setShowLogo(show: Boolean) {
        viewModelScope.launch {
            repo.prefs.setShowLogo(show)
            val prefs = repo.prefs.getSnapshot()
            val verse = repo.getCurrentVerse()
            if (verse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
            }
        }
    }

    fun setShowDate(show: Boolean) {
        viewModelScope.launch {
            repo.prefs.setShowDate(show)
            val prefs = repo.prefs.getSnapshot()
            val verse = repo.getCurrentVerse()
            if (verse != null) {
                WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
            }
        }
    }

    fun setHomePreviewPage(page: Int) {
        viewModelScope.launch {
            repo.prefs.setHomePreviewPage(page)
        }
    }

    fun selectSampleWallpaper(option: WallpaperOption) {
        viewModelScope.launch {
            repo.prefs.setWallpaper(option)
        }
    }

    fun saveCustomWallpaperFromUri(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                try {
                    val ctx = getApplication<Application>()
                    val dest = File(ctx.filesDir, "preview_wallpaper.jpg")
                    ctx.contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(dest).use { output ->
                            input.copyTo(output)
                        }
                    }
                    dest.absolutePath
                } catch (_: Exception) {
                    null
                }
            }
            if (path != null) {
                repo.prefs.setWallpaper(WallpaperOption.CUSTOM_URI, path)
                _uiState.update { it.copy(snackbarMessage = "Preview wallpaper updated") }
            } else {
                _uiState.update { it.copy(snackbarMessage = "Couldn't load that image") }
            }
        }
    }

    fun resetShuffleDeck() {
        viewModelScope.launch {
            val verse = repo.resetShuffleDeck()
            val prefs = repo.prefs.getSnapshot()
            if (verse != null) {
                WidgetUpdater.updateVerseOnlyOnAllWidgets(getApplication(), verse, prefs)
            }
            _uiState.update {
                it.copy(
                    currentVerse = verse ?: it.currentVerse,
                    snackbarMessage = "Shuffle deck reshuffled across all ${it.verseCount} verses",
                )
            }
        }
    }

    fun importBibleFromUri(uri: Uri) {
        viewModelScope.launch {
            val displayName = resolveDisplayName(uri) ?: "Imported Bible"
            _uiState.update {
                it.copy(isImporting = true, statusBanner = "Importing $displayName...")
            }
            val result = repo.importFromUri(uri, displayName.removeSuffix(".zip").removeSuffix(".json"))
            result.fold(
                onSuccess = { count ->
                    val prefs = repo.prefs.getSnapshot()
                    val verse = repo.getCurrentVerse()
                    if (verse != null) {
                        WidgetUpdater.updateAllVerseWidgetsFull(getApplication(), verse, prefs)
                    }
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            statusBanner = "",
                            currentVerse = verse ?: it.currentVerse,
                            snackbarMessage = "Imported $count verses offline",
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            statusBanner = "",
                            snackbarMessage = err.message ?: "Import failed. Select Bible-niv-master.zip or JSON.",
                        )
                    }
                },
            )
        }
    }

    suspend fun getChaptersForBook(bookIndex: Int): List<Int> =
        repo.getChaptersForBook(bookIndex)

    suspend fun getVersesForChapter(bookIndex: Int, chapter: Int): List<VerseEntity> =
        repo.getVersesForChapter(bookIndex, chapter)

    suspend fun searchVerses(query: String): List<VerseEntity> =
        repo.searchVerses(query)

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            getApplication<Application>().contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
