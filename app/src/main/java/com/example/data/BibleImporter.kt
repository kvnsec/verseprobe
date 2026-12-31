package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

/**
 * Parses either:
 * 1. The bundled pre-converted `assets/bible_niv.tsv` file (all 66 books / 31,103 verses)
 * 2. A user-selected `Bible-niv-master.zip` / `Bible-niv-main.zip` GitHub archive (nested folder safe)
 * 3. A user-selected JSON file matching `aruljohn/Bible-niv` single-book or array-of-books format
 */
object BibleImporter {

    private const val ASSET_TSV = "bible_niv.tsv"

    private val canonicalBookOrder = listOf(
        "Genesis", "Exodus", "Leviticus", "Numbers", "Deuteronomy",
        "Joshua", "Judges", "Ruth", "1 Samuel", "2 Samuel",
        "1 Kings", "2 Kings", "1 Chronicles", "2 Chronicles", "Ezra",
        "Nehemiah", "Esther", "Job", "Psalms", "Proverbs",
        "Ecclesiastes", "Song of Solomon", "Isaiah", "Jeremiah", "Lamentations",
        "Ezekiel", "Daniel", "Hosea", "Joel", "Amos",
        "Obadiah", "Jonah", "Micah", "Nahum", "Habakkuk",
        "Zephaniah", "Haggai", "Zechariah", "Malachi",
        "Matthew", "Mark", "Luke", "John", "Acts",
        "Romans", "1 Corinthians", "2 Corinthians", "Galatians", "Ephesians",
        "Philippians", "Colossians", "1 Thessalonians", "2 Thessalonians", "1 Timothy",
        "2 Timothy", "Titus", "Philemon", "Hebrews", "James",
        "1 Peter", "2 Peter", "1 John", "2 John", "3 John",
        "Jude", "Revelation",
    )

    suspend fun loadBundledAsset(context: Context): List<VerseEntity> = withContext(Dispatchers.IO) {
        val list = ArrayList<VerseEntity>(31_200)
        context.assets.open(ASSET_TSV).use { input ->
            BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                var id = 1
                while (true) {
                    val line = reader.readLine() ?: break
                    if (line.isBlank()) continue
                    val parts = line.split('\t', limit = 5)
                    if (parts.size < 5) continue
                    val bookIndex = parts[0].toIntOrNull() ?: continue
                    val book = parts[1].trim()
                    val chapter = parts[2].toIntOrNull() ?: continue
                    val verse = parts[3].toIntOrNull() ?: continue
                    val text = cleanText(parts[4])
                    if (text.isEmpty()) continue
                    list.add(
                        VerseEntity(
                            id = id++,
                            bookIndex = bookIndex,
                            book = book,
                            chapter = chapter,
                            verse = verse,
                            text = text,
                        )
                    )
                }
            }
        }
        list
    }

    suspend fun loadFromUri(context: Context, uri: Uri): List<VerseEntity> =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val isZip = isZipUri(resolver.openInputStream(uri), uri)
            val parsed = if (isZip) {
                resolver.openInputStream(uri)?.use { stream ->
                    parseBibleZip(stream)
                } ?: throw IllegalStateException("Could not open selected archive.")
            } else {
                val raw = resolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText().stripBom()
                } ?: throw IllegalStateException("Could not open selected JSON file.")
                parseBibleJson(raw)
            }

            if (parsed.isEmpty()) {
                throw IllegalStateException(
                    "No verses found. Please select Bible-niv-master.zip, Bible-niv-main.zip, or a valid JSON file."
                )
            }

            // Canonical sort & sequential ID assignment
            parsed.sortedWith(compareBy({ it.bookIndex }, { it.chapter }, { it.verse }))
                .mapIndexed { idx, v -> v.copy(id = idx + 1) }
        }

    private fun isZipUri(peekStream: InputStream?, uri: Uri): Boolean {
        val magicZip = peekStream?.use { stream ->
            val buf = ByteArray(4)
            val read = stream.read(buf)
            read >= 2 && buf[0] == 0x50.toByte() && buf[1] == 0x4B.toByte()
        } ?: false
        if (magicZip) return true
        return uri.toString().lowercase().endsWith(".zip")
    }

    private fun parseBibleZip(inputStream: InputStream): List<VerseEntity> {
        var booksOrder: List<String> = canonicalBookOrder
        val bookJsonMap = LinkedHashMap<String, String>()

        ZipInputStream(inputStream).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                if (!entry.isDirectory) {
                    val fileName = entry.name.substringAfterLast('/')
                    if (fileName.endsWith(".json", ignoreCase = true)) {
                        val content = zis.bufferedReader(Charsets.UTF_8).readText().stripBom()
                        if (fileName.equals("Books.json", ignoreCase = true)) {
                            val arr = runCatching { JSONArray(content) }.getOrNull()
                            if (arr != null && arr.length() > 0) {
                                booksOrder = (0 until arr.length()).mapNotNull {
                                    arr.optString(it).takeIf { s -> s.isNotBlank() }
                                }
                            }
                        } else if (!fileName.equals("README.json", ignoreCase = true)) {
                            val key = fileName.removeSuffix(".json")
                                .removeSuffix(".JSON")
                                .trim()
                            bookJsonMap[key] = content
                        }
                    }
                }
                zis.closeEntry()
            }
        }

        val orderLookup = HashMap<String, Int>()
        booksOrder.forEachIndexed { idx, name ->
            orderLookup[normalizeKey(name)] = idx
        }
        canonicalBookOrder.forEachIndexed { idx, name ->
            orderLookup.putIfAbsent(normalizeKey(name), idx)
        }

        val results = ArrayList<VerseEntity>(31_200)
        var fallbackIndex = 100
        for ((key, rawJson) in bookJsonMap) {
            val trimmed = rawJson.trimStart()
            if (!trimmed.startsWith("{") && !trimmed.startsWith("[")) continue
            val parsedBook = runCatching {
                if (trimmed.startsWith("{")) {
                    val obj = JSONObject(trimmed)
                    val bookName = obj.optString("book", key).ifBlank { key }
                    val idx = orderLookup[normalizeKey(bookName)]
                        ?: orderLookup[normalizeKey(key)]
                        ?: fallbackIndex++
                    parseSingleBookObject(obj, idx, bookName)
                } else {
                    emptyList()
                }
            }.getOrDefault(emptyList())
            results.addAll(parsedBook)
        }
        return results
    }

    private fun parseBibleJson(raw: String): List<VerseEntity> {
        val trimmed = raw.trimStart()
        val results = ArrayList<VerseEntity>()
        val orderLookup = canonicalBookOrder.withIndex().associate { (i, n) -> normalizeKey(n) to i }

        if (trimmed.startsWith("{")) {
            val obj = JSONObject(trimmed)
            if (obj.has("chapters")) {
                val bookName = obj.optString("book", "Book").ifBlank { "Book" }
                val idx = orderLookup[normalizeKey(bookName)] ?: 0
                results.addAll(parseSingleBookObject(obj, idx, bookName))
            } else if (obj.has("books")) {
                val arr = obj.getJSONArray("books")
                for (i in 0 until arr.length()) {
                    val bObj = arr.optJSONObject(i) ?: continue
                    val bookName = bObj.optString("book", "Book").ifBlank { "Book" }
                    val idx = orderLookup[normalizeKey(bookName)] ?: i
                    results.addAll(parseSingleBookObject(bObj, idx, bookName))
                }
            }
        } else if (trimmed.startsWith("[")) {
            val arr = JSONArray(trimmed)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                if (obj.has("chapters")) {
                    val bookName = obj.optString("book", "Book").ifBlank { "Book" }
                    val idx = orderLookup[normalizeKey(bookName)] ?: i
                    results.addAll(parseSingleBookObject(obj, idx, bookName))
                } else if (obj.has("text") && obj.has("book")) {
                    val bookName = obj.optString("book")
                    val idx = orderLookup[normalizeKey(bookName)] ?: 0
                    val chapter = obj.optInt("chapter", 1)
                    val verse = obj.optInt("verse", 1)
                    val text = cleanText(obj.optString("text"))
                    if (text.isNotEmpty()) {
                        results.add(VerseEntity(0, idx, bookName, chapter, verse, text))
                    }
                }
            }
        }
        return results
    }

    private fun parseSingleBookObject(
        obj: JSONObject,
        bookIndex: Int,
        bookName: String,
    ): List<VerseEntity> {
        val chapters = obj.optJSONArray("chapters") ?: return emptyList()
        val list = ArrayList<VerseEntity>(512)
        for (ci in 0 until chapters.length()) {
            val chObj = chapters.optJSONObject(ci) ?: continue
            val chapterNum = chObj.optString("chapter").toIntOrNull()
                ?: chObj.optInt("chapter", ci + 1)
            val verses = chObj.optJSONArray("verses") ?: continue
            for (vi in 0 until verses.length()) {
                val vObj = verses.optJSONObject(vi) ?: continue
                val verseNum = vObj.optString("verse").toIntOrNull()
                    ?: vObj.optInt("verse", vi + 1)
                val text = cleanText(vObj.optString("text"))
                if (text.isNotEmpty()) {
                    list.add(
                        VerseEntity(
                            id = 0,
                            bookIndex = bookIndex,
                            book = bookName,
                            chapter = chapterNum,
                            verse = verseNum,
                            text = text,
                        )
                    )
                }
            }
        }
        return list
    }

    private fun cleanText(raw: String): String =
        raw.replace('`', '\'')
            .replace('\t', ' ')
            .replace('\n', ' ')
            .replace('\r', ' ')
            .trim()

    private fun normalizeKey(name: String): String =
        name.lowercase().filter { it.isLetterOrDigit() }

    private fun String.stripBom(): String =
        if (startsWith("\uFEFF")) substring(1) else this
}
