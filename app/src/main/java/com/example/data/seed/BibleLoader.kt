package com.example.data.seed

import android.content.Context
import androidx.room.withTransaction
import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.JourneyMetaEntity
import com.example.data.db.PatmosDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BibleVerificationItem(
    val reference: String,
    val expectedSnippet: String,
    val actualText: String,
    val passed: Boolean
)

class BibleLoader(
    private val context: Context,
    private val database: PatmosDatabase
) {
    private val bibleDao = database.bibleDao()
    private val metaDao = database.journeyMetaDao()

    companion object {
        const val ASSET_FILE = "bible_kjv.json"
        const val TRANSLATION = "KJV"
        const val EXPECTED_BOOKS = 66
        const val EXPECTED_CHAPTERS = 1189
        const val EXPECTED_VERSES = 31102

        val VERIFICATION_SPECS = listOf(
            Triple("Genesis", 1 to 1, "In the beginning God created the heaven and the earth."),
            Triple("Isaiah", 6 to 1, "In the year that king Uzziah died I saw also the Lord sitting upon a throne"),
            Triple("Ezekiel", 1 to 1, "river of Chebar, that the heavens were opened"),
            Triple("Daniel", 7 to 9, "Ancient of days did sit, whose garment was white as snow"),
            Triple("Revelation", 1 to 9, "isle that is called Patmos, for the word of God"),
            Triple("Revelation", 4 to 1, "a door was opened in heaven"),
            Triple("Revelation", 21 to 1, "And I saw a new heaven and a new earth"),
            Triple("Revelation", 22 to 21, "The grace of our Lord Jesus Christ be with you all. Amen.")
        )
    }

    suspend fun ensureLoaded(onProgress: (Float, String) -> Unit = { _, _ -> }): JourneyMetaEntity =
        withContext(Dispatchers.IO) {
            val existingVerses = bibleDao.countVerses()
            val existingBooks = bibleDao.countBooks()
            val existingMeta = metaDao.getMeta()
            if (existingBooks == EXPECTED_BOOKS && existingVerses >= 31000 && existingMeta?.bibleVerified == true) {
                onProgress(1f, "Scriptures ready ($existingBooks books, $existingVerses verses)")
                return@withContext existingMeta
            }

            onProgress(0.05f, "Opening bundled KJV Scriptures…")
            val rawJson = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val jsonArray = JSONArray(rawJson)

            val books = ArrayList<BibleBookEntity>(jsonArray.length())
            val totalBooks = jsonArray.length()

            database.withTransaction {
                bibleDao.clearVerses()
                bibleDao.clearBooks()

                for (i in 0 until totalBooks) {
                    val bookObj = jsonArray.getJSONObject(i)
                    val bookName = bookObj.getString("name")
                    val abbrev = bookObj.optString("abbrev", bookName.take(3).lowercase())
                    val chaptersArr = bookObj.getJSONArray("chapters")
                    val bookId = i + 1
                    val testament = if (bookId <= 39) "OT" else "NT"
                    books.add(
                        BibleBookEntity(
                            id = bookId,
                            name = bookName,
                            abbrev = abbrev,
                            testament = testament,
                            chapterCount = chaptersArr.length()
                        )
                    )
                }
                bibleDao.insertBooks(books)

                val batch = ArrayList<BibleVerseEntity>(1200)
                for (i in 0 until totalBooks) {
                    val bookObj = jsonArray.getJSONObject(i)
                    val bookName = bookObj.getString("name")
                    val chaptersArr = bookObj.getJSONArray("chapters")
                    val bookId = i + 1
                    for (c in 0 until chaptersArr.length()) {
                        val chapterArr = chaptersArr.getJSONArray(c)
                        val chapterNum = c + 1
                        for (v in 0 until chapterArr.length()) {
                            val text = chapterArr.getString(v).trim()
                            batch.add(
                                BibleVerseEntity(
                                    bookId = bookId,
                                    bookName = bookName,
                                    chapter = chapterNum,
                                    verse = v + 1,
                                    text = text,
                                    translation = TRANSLATION
                                )
                            )
                            if (batch.size >= 1200) {
                                bibleDao.insertVerses(batch)
                                batch.clear()
                            }
                        }
                    }
                    val fraction = 0.08f + (i + 1).toFloat() / totalBooks.toFloat() * 0.84f
                    if (i % 4 == 0 || i == totalBooks - 1) {
                        onProgress(fraction, "Loading $bookName (${i + 1}/$totalBooks)…")
                    }
                }
                if (batch.isNotEmpty()) {
                    bibleDao.insertVerses(batch)
                }
            }

            onProgress(0.95f, "Verifying prophetic test verses…")
            val report = verifyRequiredVerses()
            val allPassed = report.all { it.passed }
            val booksCount = bibleDao.countBooks()
            val chaptersCount = bibleDao.countChapters()
            val versesCount = bibleDao.countVerses()

            val reportJson = JSONArray().apply {
                report.forEach { item ->
                    put(
                        JSONObject().apply {
                            put("reference", item.reference)
                            put("expected", item.expectedSnippet)
                            put("actual", item.actualText)
                            put("passed", item.passed)
                        }
                    )
                }
            }.toString()

            val updatedMeta = (existingMeta ?: JourneyMetaEntity()).copy(
                bibleTranslation = "King James Version (KJV — Public Domain)",
                bibleBooksCount = booksCount,
                bibleChaptersCount = chaptersCount,
                bibleVersesCount = versesCount,
                bibleVerified = allPassed && booksCount == EXPECTED_BOOKS,
                verificationReportJson = reportJson
            )
            metaDao.upsertMeta(updatedMeta)
            onProgress(1f, "Verified $booksCount books • $chaptersCount chapters • $versesCount verses")
            updatedMeta
        }

    suspend fun verifyRequiredVerses(): List<BibleVerificationItem> = withContext(Dispatchers.IO) {
        VERIFICATION_SPECS.map { (book, ref, expected) ->
            val verse = bibleDao.getSingleVerse(book, ref.first, ref.second)
            val actual = verse?.text.orEmpty()
            BibleVerificationItem(
                reference = "$book ${ref.first}:${ref.second}",
                expectedSnippet = expected,
                actualText = actual,
                passed = actual.contains(expected, ignoreCase = false)
            )
        }
    }

    fun parseVerificationReport(json: String): List<BibleVerificationItem> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                BibleVerificationItem(
                    reference = obj.optString("reference"),
                    expectedSnippet = obj.optString("expected"),
                    actualText = obj.optString("actual"),
                    passed = obj.optBoolean("passed")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
