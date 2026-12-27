package com.example.data.repository

import com.example.data.db.BibleBookEntity
import com.example.data.db.BibleVerseEntity
import com.example.data.db.BookmarkEntity
import com.example.data.db.CrossReferenceEntity
import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.JourneyMetaEntity
import com.example.data.db.NoteEntity
import com.example.data.db.PatmosDatabase
import com.example.data.db.SceneEntity
import com.example.data.db.SceneProgressEntity
import com.example.data.db.SceneVersionEntity
import com.example.data.seed.BibleLoader
import com.example.data.seed.BibleVerificationItem
import com.example.data.seed.CrossRefSeeder
import com.example.data.seed.JourneySeeder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject

class PatmosRepository(
    private val database: PatmosDatabase,
    private val bibleLoader: BibleLoader,
    private val crossRefSeeder: CrossRefSeeder,
    private val journeySeeder: JourneySeeder
) {
    private val bibleDao = database.bibleDao()
    private val sceneDao = database.sceneDao()
    private val detourDao = database.detourDao()
    private val crossRefDao = database.crossRefDao()
    private val journalDao = database.journalDao()
    private val metaDao = database.journeyMetaDao()

    // Reactive streams
    val allBooks: Flow<List<BibleBookEntity>> = bibleDao.observeBooks()
    val allScenes: Flow<List<SceneEntity>> = sceneDao.observeAllScenes()
    val activeScenes: Flow<List<SceneEntity>> = sceneDao.observeActiveScenes()
    val allHotspots: Flow<List<HotspotEntity>> = sceneDao.observeAllHotspots()
    val allDetours: Flow<List<DetourEntity>> = detourDao.observeAllDetours()
    val allCrossRefs: Flow<List<CrossReferenceEntity>> = crossRefDao.observeAll()
    val allProgress: Flow<List<SceneProgressEntity>> = journalDao.observeAllProgress()
    val allBookmarks: Flow<List<BookmarkEntity>> = journalDao.observeBookmarks()
    val allNotes: Flow<List<NoteEntity>> = journalDao.observeNotes()
    val journeyMeta: Flow<JourneyMetaEntity?> = metaDao.observeMeta()

    fun observeScene(id: Long): Flow<SceneEntity?> = sceneDao.observeScene(id)
    fun observeHotspots(sceneId: Long): Flow<List<HotspotEntity>> = sceneDao.observeHotspots(sceneId)
    fun observeDetoursForScene(sceneId: Long): Flow<List<DetourEntity>> = detourDao.observeDetoursForScene(sceneId)
    fun observeVersions(sceneId: Long): Flow<List<SceneVersionEntity>> = sceneDao.observeVersions(sceneId)
    fun observeNotesForScene(sceneId: Long): Flow<List<NoteEntity>> = journalDao.observeNotesForScene(sceneId)

    suspend fun initializeOfflineData(onProgress: (Float, String) -> Unit): JourneyMetaEntity {
        val meta = bibleLoader.ensureLoaded(onProgress)
        crossRefSeeder.ensureSeeded()
        journeySeeder.ensureSeeded()
        return metaDao.getMeta() ?: meta
    }

    suspend fun verifyBibleVerses(): List<BibleVerificationItem> = bibleLoader.verifyRequiredVerses()
    fun parseVerificationReport(json: String): List<BibleVerificationItem> = bibleLoader.parseVerificationReport(json)

    // Bible lookups
    suspend fun getChapterVerses(bookName: String, chapter: Int): List<BibleVerseEntity> =
        withContext(Dispatchers.IO) { bibleDao.getChapterVerses(bookName, chapter) }

    suspend fun getVerseRange(
        bookName: String,
        startChapter: Int,
        startVerse: Int,
        endChapter: Int,
        endVerse: Int
    ): List<BibleVerseEntity> = withContext(Dispatchers.IO) {
        bibleDao.getVerseRange(bookName, startChapter, startVerse, endChapter, endVerse)
    }

    suspend fun getMaxVerseInChapter(bookName: String, chapter: Int): Int =
        withContext(Dispatchers.IO) { bibleDao.getMaxVerseInChapter(bookName, chapter) ?: 1 }

    suspend fun searchVerses(query: String): List<BibleVerseEntity> =
        withContext(Dispatchers.IO) {
            if (query.trim().length < 2) emptyList() else bibleDao.searchVerses(query.trim())
        }

    // Progress & state
    suspend fun recordSceneVisit(sceneId: Long, scrollOffset: Int = 0) = withContext(Dispatchers.IO) {
        val current = journalDao.getProgress(sceneId)
        val now = System.currentTimeMillis()
        journalDao.upsertProgress(
            (current ?: SceneProgressEntity(sceneId = sceneId)).copy(
                lastVisitedAt = now,
                lastScrollOffset = if (scrollOffset > 0) scrollOffset else (current?.lastScrollOffset ?: 0),
                visitCount = (current?.visitCount ?: 0) + 1
            )
        )
        val meta = metaDao.getMeta() ?: JourneyMetaEntity()
        metaDao.upsertMeta(meta.copy(lastSceneId = sceneId, lastDetourId = null))
    }

    suspend fun saveScrollOffset(sceneId: Long, offset: Int) = withContext(Dispatchers.IO) {
        val current = journalDao.getProgress(sceneId) ?: SceneProgressEntity(sceneId = sceneId)
        journalDao.upsertProgress(current.copy(lastScrollOffset = offset, lastVisitedAt = System.currentTimeMillis()))
    }

    suspend fun setSceneCompleted(sceneId: Long, completed: Boolean) = withContext(Dispatchers.IO) {
        val current = journalDao.getProgress(sceneId) ?: SceneProgressEntity(sceneId = sceneId)
        journalDao.upsertProgress(
            current.copy(
                isCompleted = completed,
                completedAt = if (completed) System.currentTimeMillis() else null,
                lastVisitedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setLastDetour(detourId: Long?) = withContext(Dispatchers.IO) {
        val meta = metaDao.getMeta() ?: JourneyMetaEntity()
        metaDao.upsertMeta(meta.copy(lastDetourId = detourId))
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        journalDao.clearProgress()
        val firstId = sceneDao.getAllScenes().firstOrNull { it.status != "Archived" }?.id
        val meta = metaDao.getMeta() ?: JourneyMetaEntity()
        metaDao.upsertMeta(meta.copy(lastSceneId = firstId, lastDetourId = null))
    }

    // Bookmarks & Notes
    suspend fun addBookmark(sceneId: Long?, detourId: Long?, refLabel: String, title: String, excerpt: String = "") {
        journalDao.insertBookmark(
            BookmarkEntity(sceneId = sceneId, detourId = detourId, referenceLabel = refLabel, title = title, noteExcerpt = excerpt)
        )
    }

    suspend fun deleteBookmark(id: Long) = journalDao.deleteBookmarkById(id)

    suspend fun addNote(sceneId: Long?, detourId: Long?, refLabel: String, body: String) {
        if (body.isBlank()) return
        journalDao.insertNote(
            NoteEntity(sceneId = sceneId, detourId = detourId, referenceLabel = refLabel, body = body.trim())
        )
    }

    suspend fun updateNote(note: NoteEntity) {
        journalDao.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(id: Long) = journalDao.deleteNoteById(id)

    // Creator operations
    suspend fun saveSceneWithVersion(scene: SceneEntity, versionNote: String): Long = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val isNew = scene.id == 0L
        val nextVer = if (isNew) 1 else scene.versionNumber + 1
        val savedId = if (isNew) {
            val count = sceneDao.countScenes()
            sceneDao.insertScene(scene.copy(orderIndex = count, versionNumber = 1, createdAt = now, updatedAt = now))
        } else {
            val updated = scene.copy(versionNumber = nextVer, updatedAt = now)
            sceneDao.updateScene(updated)
            scene.id
        }
        val stored = sceneDao.getScene(savedId) ?: return@withContext savedId
        sceneDao.insertVersion(
            SceneVersionEntity(
                sceneId = savedId,
                versionNumber = stored.versionNumber,
                status = stored.status,
                snapshotJson = snapshotOf(stored),
                note = versionNote
            )
        )
        savedId
    }

    suspend fun restoreVersion(version: SceneVersionEntity) = withContext(Dispatchers.IO) {
        val current = sceneDao.getScene(version.sceneId) ?: return@withContext
        val o = JSONObject(version.snapshotJson)
        val restored = current.copy(
            title = o.optString("title", current.title),
            bookName = o.optString("bookName", current.bookName),
            startChapter = o.optInt("startChapter", current.startChapter),
            startVerse = o.optInt("startVerse", current.startVerse),
            endChapter = o.optInt("endChapter", current.endChapter),
            endVerse = o.optInt("endVerse", current.endVerse),
            summary = o.optString("summary", current.summary),
            narrationDraft = o.optString("narrationDraft", current.narrationDraft),
            paletteKey = o.optString("paletteKey", current.paletteKey),
            atmosphere = o.optString("atmosphere", current.atmosphere),
            symbols = o.optString("symbols", current.symbols),
            status = "Creator-Edited",
            versionNumber = current.versionNumber + 1,
            updatedAt = System.currentTimeMillis()
        )
        sceneDao.updateScene(restored)
        sceneDao.insertVersion(
            SceneVersionEntity(
                sceneId = restored.id,
                versionNumber = restored.versionNumber,
                status = restored.status,
                snapshotJson = snapshotOf(restored),
                note = "Restored from v${version.versionNumber}"
            )
        )
    }

    suspend fun moveScene(sceneId: Long, delta: Int) = withContext(Dispatchers.IO) {
        val list = sceneDao.getAllScenes().toMutableList()
        val idx = list.indexOfFirst { it.id == sceneId }
        val target = idx + delta
        if (idx < 0 || target !in list.indices) return@withContext
        val item = list.removeAt(idx)
        list.add(target, item)
        reindexAndSave(list)
    }

    suspend fun moveSceneBefore(sceneId: Long, targetBeforeId: Long) = withContext(Dispatchers.IO) {
        val list = sceneDao.getAllScenes().toMutableList()
        val srcIdx = list.indexOfFirst { it.id == sceneId }
        if (srcIdx < 0) return@withContext
        val item = list.removeAt(srcIdx)
        val dstIdx = list.indexOfFirst { it.id == targetBeforeId }
        if (dstIdx < 0) return@withContext
        list.add(dstIdx, item)
        reindexAndSave(list)
    }

    private suspend fun reindexAndSave(list: List<SceneEntity>) {
        val updated = list.mapIndexed { idx, s -> s.copy(orderIndex = idx) }
        sceneDao.updateScenes(updated)
    }

    suspend fun duplicateScene(sceneId: Long): Long? = withContext(Dispatchers.IO) {
        val orig = sceneDao.getScene(sceneId) ?: return@withContext null
        val all = sceneDao.getAllScenes()
        val copy = orig.copy(
            id = 0L,
            title = "${orig.title} (Copy)",
            orderIndex = all.size,
            status = "Draft",
            versionNumber = 1,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val newId = sceneDao.insertScene(copy)
        sceneDao.getHotspots(sceneId).forEach { h ->
            sceneDao.insertHotspot(h.copy(id = 0L, sceneId = newId))
        }
        newId
    }

    suspend fun deleteScene(sceneId: Long) = withContext(Dispatchers.IO) {
        sceneDao.deleteHotspotsForScene(sceneId)
        detourDao.deleteDetoursForScene(sceneId)
        sceneDao.deleteVersionsForScene(sceneId)
        sceneDao.deleteSceneById(sceneId)
        reindexAndSave(sceneDao.getAllScenes())
    }

    suspend fun splitScene(sceneId: Long, parts: Int): List<Long> = withContext(Dispatchers.IO) {
        val orig = sceneDao.getScene(sceneId) ?: return@withContext emptyList()
        val clampedParts = parts.coerceIn(2, 4)
        val verses = bibleDao.getVerseRange(orig.bookName, orig.startChapter, orig.startVerse, orig.endChapter, orig.endVerse)
        if (verses.size < clampedParts) return@withContext emptyList()

        val chunkSize = (verses.size + clampedParts - 1) / clampedParts
        val chunks = verses.chunked(chunkSize)
        val createdIds = mutableListOf<Long>()

        val all = sceneDao.getAllScenes().toMutableList()
        val insertPos = all.indexOfFirst { it.id == sceneId }.coerceAtLeast(0)
        all.removeAt(insertPos)

        chunks.forEachIndexed { idx, chunk ->
            val first = chunk.first()
            val last = chunk.last()
            val partScene = orig.copy(
                id = if (idx == 0) orig.id else 0L,
                title = "${orig.title} (Part ${idx + 1})",
                startChapter = first.chapter,
                startVerse = first.verse,
                endChapter = last.chapter,
                endVerse = last.verse,
                status = "Creator-Edited",
                mapLabel = "${orig.stageNumber}.${idx + 1} ${orig.stageLabel.take(8)}",
                versionNumber = if (idx == 0) orig.versionNumber + 1 else 1,
                updatedAt = System.currentTimeMillis()
            )
            val id = if (idx == 0) {
                sceneDao.updateScene(partScene)
                orig.id
            } else {
                sceneDao.insertScene(partScene)
            }
            createdIds.add(id)
            all.add(insertPos + idx, sceneDao.getScene(id) ?: partScene.copy(id = id))
        }
        reindexAndSave(all)
        createdIds
    }

    suspend fun combineWithNextScene(sceneId: Long): Boolean = withContext(Dispatchers.IO) {
        val all = sceneDao.getAllScenes()
        val idx = all.indexOfFirst { it.id == sceneId }
        if (idx < 0 || idx >= all.lastIndex) return@withContext false
        val first = all[idx]
        val second = all[idx + 1]
        if (first.bookName != second.bookName) return@withContext false
        val merged = first.copy(
            title = "${first.title} & ${second.title}".take(60),
            endChapter = second.endChapter,
            endVerse = second.endVerse,
            summary = "${first.summary}\n${second.summary}".trim(),
            symbols = (first.symbolList() + second.symbolList()).distinct().joinToString(", "),
            status = "Creator-Edited",
            versionNumber = first.versionNumber + 1,
            updatedAt = System.currentTimeMillis()
        )
        sceneDao.updateScene(merged)
        deleteScene(second.id)
        true
    }

    suspend fun addHotspot(hotspot: HotspotEntity) = sceneDao.insertHotspot(hotspot)
    suspend fun deleteHotspot(id: Long) = sceneDao.deleteHotspotById(id)

    suspend fun createDetour(detour: DetourEntity): Long = detourDao.insertDetour(detour)
    suspend fun deleteDetour(id: Long) = detourDao.deleteDetourById(id)

    suspend fun updateCrossRefStatus(id: Long, status: String) = crossRefDao.updateReviewStatus(id, status)

    suspend fun acceptCrossRefAsDetour(ref: CrossReferenceEntity, sceneId: Long): Long = withContext(Dispatchers.IO) {
        crossRefDao.updateReviewStatus(ref.id, "Accepted")
        detourDao.insertDetour(
            DetourEntity(
                returnSceneId = sceneId,
                title = "${ref.prophetName}: ${ref.targetRefLabel()}",
                prophetName = ref.prophetName,
                setting = "Biblical environment of ${ref.targetBook} ${ref.targetChapter}",
                bookName = ref.targetBook,
                startChapter = ref.targetChapter,
                startVerse = ref.targetStartVerse,
                endChapter = ref.targetChapter,
                endVerse = ref.targetEndVerse,
                visualEnvironment = "Reverent vision inspired by ${ref.sharedSymbols}",
                paletteKey = "throne",
                artworkKey = "PROCEDURAL",
                description = ref.explanation,
                symbols = ref.sharedSymbols,
                narration = "Creator Narration: Enter ${ref.prophetName}'s vision at ${ref.targetRefLabel()}. ${ref.explanation}",
                connectionExplanation = "${ref.label}: ${ref.explanation} (${ref.sourceNote})",
                connectionLabel = ref.label,
                portalType = ref.suggestedPortalType,
                altText = "Prophetic detour visual linking to ${ref.targetRefLabel()}",
                status = "Draft",
                sourceConnectionId = ref.id
            )
        )
    }

    private fun snapshotOf(s: SceneEntity): String = JSONObject().apply {
        put("title", s.title)
        put("bookName", s.bookName)
        put("startChapter", s.startChapter)
        put("startVerse", s.startVerse)
        put("endChapter", s.endChapter)
        put("endVerse", s.endVerse)
        put("summary", s.summary)
        put("narrationDraft", s.narrationDraft)
        put("paletteKey", s.paletteKey)
        put("atmosphere", s.atmosphere)
        put("symbols", s.symbols)
    }.toString()
}
