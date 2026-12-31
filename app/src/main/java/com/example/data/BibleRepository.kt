package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.SecureRandom

class BibleRepository private constructor(private val context: Context) {

    private val database = BibleDatabase.getInstance(context)
    private val dao = database.bibleDao()
    val prefs = PreferencesManager(context)

    private val engineMutex = Mutex()
    private val secureRandom = SecureRandom()

    val preferencesFlow: Flow<DailyVersePreferences> = prefs.preferencesFlow
    val verseCountFlow: Flow<Int> = dao.observeVerseCount()
    val bookCountFlow: Flow<Int> = dao.observeBookCount()
    val booksFlow: Flow<List<BookSummary>> = dao.observeBooks()
    val recentCountFlow: Flow<Int> = dao.observeRecentCount()

    suspend fun ensureInitialized(onProgress: ((String) -> Unit)? = null): VerseEntity? =
        engineMutex.withLock {
            withContext(Dispatchers.IO) {
                var totalVerses = dao.getVerseCount()
                if (totalVerses == 0) {
                    onProgress?.invoke("Importing 66 books (NIV)...")
                    val imported = BibleImporter.loadBundledAsset(context)
                    if (imported.isNotEmpty()) {
                        dao.replaceAllVerses(imported)
                        totalVerses = imported.size
                        prefs.setBibleSourceLabel("NIV (66 books)")
                    }
                }

                if (totalVerses == 0) return@withContext null

                // Build or rebuild the non-repeating shuffled deck if needed
                val deckCount = dao.getDeckCount()
                if (deckCount != totalVerses) {
                    onProgress?.invoke("Preparing non-repeating shuffle deck...")
                    val snapshot = prefs.getSnapshot()
                    rebuildDeckLocked(totalVerses, avoidFirstId = snapshot.currentVerseId)
                }

                // Ensure a valid initial verse is selected
                val snapshot = prefs.getSnapshot()
                var current = if (snapshot.currentVerseId > 0) {
                    dao.getVerseById(snapshot.currentVerseId)
                } else {
                    null
                }

                if (current == null) {
                    // Start on Philippians 2:8 (matching preview) if available, otherwise first deck item
                    current = dao.findVerse("Philippians", 2, 8) ?: drawNextVerseLocked()
                    if (current != null) {
                        prefs.setCurrentVerse(current.id)
                        recordRecentLocked(current.id)
                    }
                }
                current
            }
        }

    suspend fun getCurrentVerse(): VerseEntity? = withContext(Dispatchers.IO) {
        val snapshot = prefs.getSnapshot()
        val id = if (snapshot.mode == VerseMode.PIN && snapshot.pinnedVerseId > 0) {
            snapshot.pinnedVerseId
        } else {
            snapshot.currentVerseId
        }
        val verse = if (id > 0) dao.getVerseById(id) else null
        verse ?: ensureInitialized()
    }

    fun observeVerseById(verseId: Int): Flow<VerseEntity?> = dao.observeVerseById(verseId)

    /**
     * Draws the next guaranteed non-repeating verse from the persistent shuffled deck in Room.
     * Never repeats the immediately preceding verse, never repeats any verse within the full
     * deck cycle, and also guards against the last 2,000 recent_verse_ids across re-shuffles.
     */
    suspend fun showNextRandomVerse(): VerseEntity? = engineMutex.withLock {
        withContext(Dispatchers.IO) {
            if (dao.getVerseCount() == 0) return@withContext null
            val next = drawNextVerseLocked()
            if (next != null) {
                prefs.setCurrentVerse(next.id)
                recordRecentLocked(next.id)
            }
            next
        }
    }

    /**
     * Called by scheduled alarms/workers: only rotates the verse when in SHUFFLE mode.
     */
    suspend fun advanceOnScheduleIfShuffle(): VerseEntity? = engineMutex.withLock {
        withContext(Dispatchers.IO) {
            val snapshot = prefs.getSnapshot()
            if (snapshot.mode == VerseMode.PIN && snapshot.pinnedVerseId > 0) {
                return@withContext dao.getVerseById(snapshot.pinnedVerseId)
            }
            if (dao.getVerseCount() == 0) return@withContext null
            val next = drawNextVerseLocked()
            if (next != null) {
                prefs.setCurrentVerse(next.id)
                recordRecentLocked(next.id)
            }
            next
        }
    }

    suspend fun pinVerse(verseId: Int): VerseEntity? = withContext(Dispatchers.IO) {
        val target = dao.getVerseById(verseId) ?: return@withContext null
        prefs.setPinnedVerse(target.id)
        target
    }

    suspend fun setMode(mode: VerseMode): VerseEntity? = withContext(Dispatchers.IO) {
        prefs.setMode(mode)
        if (mode == VerseMode.PIN) {
            val snapshot = prefs.getSnapshot()
            val pinId = if (snapshot.pinnedVerseId > 0) snapshot.pinnedVerseId else snapshot.currentVerseId
            if (pinId > 0) {
                prefs.setPinnedVerse(pinId)
                return@withContext dao.getVerseById(pinId)
            }
        }
        getCurrentVerse()
    }

    suspend fun resetShuffleDeck(): VerseEntity? = engineMutex.withLock {
        withContext(Dispatchers.IO) {
            val total = dao.getVerseCount()
            if (total == 0) return@withContext null
            val snapshot = prefs.getSnapshot()
            dao.clearRecent()
            rebuildDeckLocked(total, avoidFirstId = snapshot.currentVerseId)
            prefs.updateDeckState(cursor = 0, cycleCount = 1, lastVerseId = snapshot.currentVerseId)
            val next = drawNextVerseLocked()
            if (next != null) {
                prefs.setCurrentVerse(next.id)
                recordRecentLocked(next.id)
            }
            next
        }
    }

    suspend fun getChaptersForBook(bookIndex: Int): List<Int> = withContext(Dispatchers.IO) {
        dao.getChaptersForBook(bookIndex)
    }

    suspend fun getVersesForChapter(bookIndex: Int, chapter: Int): List<VerseEntity> =
        withContext(Dispatchers.IO) {
            dao.getVersesForChapter(bookIndex, chapter)
        }

    suspend fun searchVerses(query: String): List<VerseEntity> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) emptyList() else dao.searchVerses(trimmed)
    }

    suspend fun importFromUri(uri: Uri, displayLabel: String): Result<Int> = engineMutex.withLock {
        withContext(Dispatchers.IO) {
            runCatching {
                val parsed = BibleImporter.loadFromUri(context, uri)
                dao.replaceAllVerses(parsed)
                rebuildDeckLocked(parsed.size, avoidFirstId = -1)
                prefs.updateDeckState(cursor = 0, cycleCount = 1, lastVerseId = -1)
                prefs.setBibleSourceLabel(displayLabel)
                val first = dao.findVerse("Philippians", 2, 8) ?: drawNextVerseLocked()
                if (first != null) {
                    prefs.setCurrentVerse(first.id)
                    recordRecentLocked(first.id)
                }
                parsed.size
            }
        }
    }

    private suspend fun drawNextVerseLocked(): VerseEntity? {
        val total = dao.getVerseCount()
        if (total == 0) return null

        var deckCount = dao.getDeckCount()
        val snapshot = prefs.getSnapshot()
        var cursor = snapshot.deckCursor
        var cycle = snapshot.deckCycleCount
        val currentId = snapshot.currentVerseId

        if (deckCount != total || cursor >= deckCount) {
            cycle = if (deckCount == total && cursor >= deckCount) cycle + 1 else cycle
            rebuildDeckLocked(total, avoidFirstId = currentId)
            deckCount = total
            cursor = 0
            prefs.updateDeckState(cursor = 0, cycleCount = cycle, lastVerseId = currentId)
        }

        val recentSet = if (total > RECENT_HISTORY_LIMIT + 50) {
            dao.getRecentVerseIds(RECENT_HISTORY_LIMIT).toHashSet()
        } else {
            emptySet()
        }

        var attempts = 0
        var chosenId: Int? = null
        while (attempts < 25) {
            if (cursor >= deckCount) {
                cycle += 1
                rebuildDeckLocked(total, avoidFirstId = currentId)
                cursor = 0
            }
            val candidateId = dao.getVerseIdAtDeckPosition(cursor)
            cursor += 1
            attempts += 1
            if (candidateId != null && candidateId != currentId && candidateId !in recentSet) {
                chosenId = candidateId
                break
            }
            // Fallback on last attempt if somehow all candidates matched
            if (candidateId != null && candidateId != currentId && chosenId == null) {
                chosenId = candidateId
            }
        }

        val finalId = chosenId ?: dao.getFirstVerse()?.id ?: return null
        prefs.updateDeckState(cursor = cursor, cycleCount = cycle, lastVerseId = finalId)
        return dao.getVerseById(finalId)
    }

    private suspend fun rebuildDeckLocked(expectedCount: Int, avoidFirstId: Int) {
        val allIds = dao.getAllVerseIds().toMutableList()
        if (allIds.size < 2) {
            dao.replaceDeck(allIds.mapIndexed { idx, id -> VerseDeckEntity(idx, id) })
            return
        }
        // Cryptographically strong Fisher-Yates shuffle
        for (i in allIds.size - 1 downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = allIds[i]
            allIds[i] = allIds[j]
            allIds[j] = tmp
        }
        // Guarantee the new deck never starts with the verse just shown
        if (avoidFirstId > 0 && allIds[0] == avoidFirstId) {
            val swapIdx = 1 + secureRandom.nextInt(allIds.size - 1)
            val tmp = allIds[0]
            allIds[0] = allIds[swapIdx]
            allIds[swapIdx] = tmp
        }
        val entries = ArrayList<VerseDeckEntity>(allIds.size)
        for (i in allIds.indices) {
            entries.add(VerseDeckEntity(position = i, verseId = allIds[i]))
        }
        dao.replaceDeck(entries)
    }

    private suspend fun recordRecentLocked(verseId: Int) {
        dao.insertRecent(RecentVerseEntity(verseId = verseId, shownAt = System.currentTimeMillis()))
        dao.trimRecent(RECENT_HISTORY_LIMIT)
    }

    companion object {
        const val RECENT_HISTORY_LIMIT = 2000

        @Volatile
        private var instance: BibleRepository? = null

        fun getInstance(context: Context): BibleRepository {
            return instance ?: synchronized(this) {
                instance ?: BibleRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
