package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {

    @Query("SELECT COUNT(*) FROM verses")
    fun observeVerseCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun getVerseCount(): Int

    @Query("SELECT COUNT(DISTINCT bookIndex) FROM verses")
    fun observeBookCount(): Flow<Int>

    @Query("SELECT id FROM verses ORDER BY bookIndex, chapter, verse")
    suspend fun getAllVerseIds(): List<Int>

    @Query("SELECT * FROM verses WHERE id = :id LIMIT 1")
    suspend fun getVerseById(id: Int): VerseEntity?

    @Query("SELECT * FROM verses WHERE id = :id LIMIT 1")
    fun observeVerseById(id: Int): Flow<VerseEntity?>

    @Query(
        "SELECT * FROM verses WHERE LOWER(book) = LOWER(:book) AND chapter = :chapter AND verse = :verse LIMIT 1"
    )
    suspend fun findVerse(book: String, chapter: Int, verse: Int): VerseEntity?

    @Query("SELECT * FROM verses ORDER BY id ASC LIMIT 1")
    suspend fun getFirstVerse(): VerseEntity?

    @Query(
        """
        SELECT bookIndex, book, COUNT(DISTINCT chapter) AS chapterCount, COUNT(*) AS verseCount
        FROM verses
        GROUP BY bookIndex, book
        ORDER BY bookIndex ASC
        """
    )
    fun observeBooks(): Flow<List<BookSummary>>

    @Query(
        "SELECT DISTINCT chapter FROM verses WHERE bookIndex = :bookIndex ORDER BY chapter ASC"
    )
    suspend fun getChaptersForBook(bookIndex: Int): List<Int>

    @Query(
        "SELECT * FROM verses WHERE bookIndex = :bookIndex AND chapter = :chapter ORDER BY verse ASC"
    )
    suspend fun getVersesForChapter(bookIndex: Int, chapter: Int): List<VerseEntity>

    @Query(
        """
        SELECT * FROM verses
        WHERE text LIKE '%' || :query || '%'
           OR (book || ' ' || chapter || ':' || verse) LIKE '%' || :query || '%'
           OR book LIKE '%' || :query || '%'
        ORDER BY bookIndex ASC, chapter ASC, verse ASC
        LIMIT 80
        """
    )
    suspend fun searchVerses(query: String): List<VerseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerses(verses: List<VerseEntity>)

    @Query("DELETE FROM verses")
    suspend fun deleteAllVerses()

    @Query("SELECT COUNT(*) FROM verse_deck")
    suspend fun getDeckCount(): Int

    @Query("SELECT verseId FROM verse_deck WHERE position = :position LIMIT 1")
    suspend fun getVerseIdAtDeckPosition(position: Int): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeckEntries(entries: List<VerseDeckEntity>)

    @Query("DELETE FROM verse_deck")
    suspend fun clearDeck()

    @Query("SELECT verseId FROM recent_verse_ids ORDER BY shownAt DESC, id DESC LIMIT :limit")
    suspend fun getRecentVerseIds(limit: Int): List<Int>

    @Query("SELECT COUNT(*) FROM recent_verse_ids")
    fun observeRecentCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(entry: RecentVerseEntity)

    @Query(
        """
        DELETE FROM recent_verse_ids
        WHERE id NOT IN (
            SELECT id FROM recent_verse_ids ORDER BY shownAt DESC, id DESC LIMIT :keepCount
        )
        """
    )
    suspend fun trimRecent(keepCount: Int)

    @Query("DELETE FROM recent_verse_ids")
    suspend fun clearRecent()

    @Transaction
    suspend fun replaceAllVerses(verses: List<VerseEntity>) {
        deleteAllVerses()
        clearDeck()
        clearRecent()
        verses.chunked(500).forEach { chunk -> insertVerses(chunk) }
    }

    @Transaction
    suspend fun replaceDeck(entries: List<VerseDeckEntity>) {
        clearDeck()
        entries.chunked(1000).forEach { chunk -> insertDeckEntries(chunk) }
    }
}
