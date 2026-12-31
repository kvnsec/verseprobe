package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verses",
    indices = [
        Index(value = ["bookIndex", "chapter", "verse"]),
        Index(value = ["book"]),
    ],
)
data class VerseEntity(
    @PrimaryKey val id: Int,
    val bookIndex: Int,
    val book: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
) {
    val reference: String
        get() = "$book $chapter:$verse"
}

@Entity(
    tableName = "verse_deck",
    indices = [Index(value = ["verseId"])],
)
data class VerseDeckEntity(
    @PrimaryKey val position: Int,
    val verseId: Int,
)

@Entity(
    tableName = "recent_verse_ids",
    indices = [Index(value = ["verseId"]), Index(value = ["shownAt"])],
)
data class RecentVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val verseId: Int,
    val shownAt: Long,
)

data class BookSummary(
    val bookIndex: Int,
    val book: String,
    val chapterCount: Int,
    val verseCount: Int,
)
