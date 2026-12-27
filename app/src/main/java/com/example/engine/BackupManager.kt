package com.example.engine

import android.content.Context
import android.net.Uri
import com.example.data.db.BookmarkEntity
import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.NoteEntity
import com.example.data.db.PatmosDatabase
import com.example.data.db.SceneEntity
import com.example.data.db.SceneProgressEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class BackupManager(
    private val context: Context,
    private val database: PatmosDatabase
) {
    suspend fun exportJourneyJson(): String = withContext(Dispatchers.IO) {
        val scenes = database.sceneDao().getAllScenes()
        val hotspots = database.sceneDao().getAllHotspots()
        val detours = database.detourDao().getAllDetours()
        val bookmarks = database.journalDao().getAllBookmarks()
        val notes = database.journalDao().getAllNotes()
        val progress = database.journalDao().getAllProgress()

        JSONObject().apply {
            put("app", "Patmos Vision")
            put("formatVersion", 1)
            put("exportedAt", System.currentTimeMillis())
            put("scenes", JSONArray().apply {
                scenes.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("orderIndex", s.orderIndex)
                        put("title", s.title)
                        put("stageNumber", s.stageNumber)
                        put("stageLabel", s.stageLabel)
                        put("bookName", s.bookName)
                        put("startChapter", s.startChapter)
                        put("startVerse", s.startVerse)
                        put("endChapter", s.endChapter)
                        put("endVerse", s.endVerse)
                        put("translation", s.translation)
                        put("summary", s.summary)
                        put("creatorInstruction", s.creatorInstruction)
                        put("atmosphere", s.atmosphere)
                        put("mainLocation", s.mainLocation)
                        put("characters", s.characters)
                        put("symbols", s.symbols)
                        put("paletteKey", s.paletteKey)
                        put("visualStyleOverride", s.visualStyleOverride)
                        put("cameraDirection", s.cameraDirection)
                        put("movementStyle", s.movementStyle)
                        put("interactionInstructions", s.interactionInstructions)
                        put("narrationDraft", s.narrationDraft)
                        put("narrationStyle", s.narrationStyle)
                        put("durationSeconds", s.durationSeconds)
                        put("transitionType", s.transitionType)
                        put("artworkKey", s.artworkKey)
                        put("isProceduralVisual", s.isProceduralVisual)
                        put("status", s.status)
                        put("versionNumber", s.versionNumber)
                        put("altText", s.altText)
                        put("accessibilityDescription", s.accessibilityDescription)
                        put("contentWarning", s.contentWarning)
                        put("mapLabel", s.mapLabel)
                        put("isTransitionScene", s.isTransitionScene)
                        put("customTransitionText", s.customTransitionText)
                        put("mapXFraction", s.mapXFraction.toDouble())
                    })
                }
            })
            put("hotspots", JSONArray().apply {
                hotspots.forEach { h ->
                    put(JSONObject().apply {
                        put("sceneId", h.sceneId)
                        put("label", h.label)
                        put("symbolName", h.symbolName)
                        put("xFraction", h.xFraction.toDouble())
                        put("yFraction", h.yFraction.toDouble())
                        put("targetType", h.targetType)
                        put("description", h.description)
                        put("contentLabel", h.contentLabel)
                        put("linkedDetourId", h.linkedDetourId ?: JSONObject.NULL)
                    })
                }
            })
            put("detours", JSONArray().apply {
                detours.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("returnSceneId", d.returnSceneId)
                        put("title", d.title)
                        put("prophetName", d.prophetName)
                        put("setting", d.setting)
                        put("bookName", d.bookName)
                        put("startChapter", d.startChapter)
                        put("startVerse", d.startVerse)
                        put("endChapter", d.endChapter)
                        put("endVerse", d.endVerse)
                        put("visualEnvironment", d.visualEnvironment)
                        put("paletteKey", d.paletteKey)
                        put("artworkKey", d.artworkKey)
                        put("description", d.description)
                        put("symbols", d.symbols)
                        put("narration", d.narration)
                        put("connectionExplanation", d.connectionExplanation)
                        put("connectionLabel", d.connectionLabel)
                        put("portalType", d.portalType)
                        put("status", d.status)
                        put("altText", d.altText)
                        put("orderInScene", d.orderInScene)
                    })
                }
            })
            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("sceneId", b.sceneId ?: JSONObject.NULL)
                        put("detourId", b.detourId ?: JSONObject.NULL)
                        put("referenceLabel", b.referenceLabel)
                        put("title", b.title)
                        put("noteExcerpt", b.noteExcerpt)
                        put("createdAt", b.createdAt)
                    })
                }
            })
            put("notes", JSONArray().apply {
                notes.forEach { n ->
                    put(JSONObject().apply {
                        put("sceneId", n.sceneId ?: JSONObject.NULL)
                        put("detourId", n.detourId ?: JSONObject.NULL)
                        put("referenceLabel", n.referenceLabel)
                        put("body", n.body)
                        put("createdAt", n.createdAt)
                        put("updatedAt", n.updatedAt)
                    })
                }
            })
            put("progress", JSONArray().apply {
                progress.forEach { p ->
                    put(JSONObject().apply {
                        put("sceneId", p.sceneId)
                        put("isCompleted", p.isCompleted)
                        put("completedAt", p.completedAt ?: JSONObject.NULL)
                        put("lastScrollOffset", p.lastScrollOffset)
                        put("lastVisitedAt", p.lastVisitedAt)
                        put("visitCount", p.visitCount)
                    })
                }
            })
        }.toString(2)
    }

    suspend fun writeToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val json = exportJourneyJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open file for writing.")
            json.length
        }
    }

    suspend fun importFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                it.readText()
            } ?: error("Could not open selected backup file.")
            importJourneyJson(json)
        }
    }

    suspend fun importJourneyJson(jsonText: String): String = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonText)
        val scenesArr = root.optJSONArray("scenes") ?: error("Invalid backup: missing 'scenes'.")
        val sceneDao = database.sceneDao()
        val detourDao = database.detourDao()
        val journalDao = database.journalDao()

        val importedScenes = (0 until scenesArr.length()).map { i ->
            val o = scenesArr.getJSONObject(i)
            SceneEntity(
                id = o.optLong("id", 0L),
                orderIndex = o.optInt("orderIndex", i),
                title = o.getString("title"),
                stageNumber = o.optInt("stageNumber", i + 1),
                stageLabel = o.optString("stageLabel", "Scene"),
                bookName = o.optString("bookName", "Revelation"),
                startChapter = o.optInt("startChapter", 1),
                startVerse = o.optInt("startVerse", 1),
                endChapter = o.optInt("endChapter", 1),
                endVerse = o.optInt("endVerse", 1),
                translation = o.optString("translation", "KJV"),
                summary = o.optString("summary", ""),
                creatorInstruction = o.optString("creatorInstruction", ""),
                atmosphere = o.optString("atmosphere", "Reverent"),
                mainLocation = o.optString("mainLocation", ""),
                characters = o.optString("characters", ""),
                symbols = o.optString("symbols", ""),
                paletteKey = o.optString("paletteKey", "patmos"),
                visualStyleOverride = o.optString("visualStyleOverride", ""),
                cameraDirection = o.optString("cameraDirection", ""),
                movementStyle = o.optString("movementStyle", ""),
                interactionInstructions = o.optString("interactionInstructions", ""),
                narrationDraft = o.optString("narrationDraft", ""),
                narrationStyle = o.optString("narrationStyle", ""),
                durationSeconds = o.optInt("durationSeconds", 75),
                transitionType = o.optString("transitionType", "Cross-dissolve"),
                artworkKey = o.optString("artworkKey", "PROCEDURAL"),
                isProceduralVisual = o.optBoolean("isProceduralVisual", true),
                status = o.optString("status", "Published"),
                versionNumber = o.optInt("versionNumber", 1),
                altText = o.optString("altText", ""),
                accessibilityDescription = o.optString("accessibilityDescription", ""),
                contentWarning = o.optString("contentWarning", ""),
                mapLabel = o.optString("mapLabel", o.getString("title").take(14)),
                isTransitionScene = o.optBoolean("isTransitionScene", false),
                customTransitionText = o.optString("customTransitionText", ""),
                mapXFraction = o.optDouble("mapXFraction", 0.5).toFloat()
            )
        }

        sceneDao.clearHotspots()
        detourDao.clearDetours()
        sceneDao.clearScenes()
        sceneDao.insertScenes(importedScenes)

        val detoursArr = root.optJSONArray("detours") ?: JSONArray()
        val importedDetours = (0 until detoursArr.length()).map { i ->
            val o = detoursArr.getJSONObject(i)
            DetourEntity(
                id = o.optLong("id", 0L),
                returnSceneId = o.getLong("returnSceneId"),
                title = o.getString("title"),
                prophetName = o.optString("prophetName", "Prophet"),
                setting = o.optString("setting", ""),
                bookName = o.optString("bookName", "Isaiah"),
                startChapter = o.optInt("startChapter", 6),
                startVerse = o.optInt("startVerse", 1),
                endChapter = o.optInt("endChapter", 6),
                endVerse = o.optInt("endVerse", 8),
                visualEnvironment = o.optString("visualEnvironment", ""),
                paletteKey = o.optString("paletteKey", "throne"),
                artworkKey = o.optString("artworkKey", "PROCEDURAL"),
                description = o.optString("description", ""),
                symbols = o.optString("symbols", ""),
                narration = o.optString("narration", ""),
                connectionExplanation = o.optString("connectionExplanation", ""),
                connectionLabel = o.optString("connectionLabel", "Shared Imagery"),
                portalType = o.optString("portalType", "Doorway of Light"),
                status = o.optString("status", "Published"),
                altText = o.optString("altText", ""),
                orderInScene = o.optInt("orderInScene", i)
            )
        }
        if (importedDetours.isNotEmpty()) detourDao.insertDetours(importedDetours)

        val hotspotsArr = root.optJSONArray("hotspots") ?: JSONArray()
        val importedHotspots = (0 until hotspotsArr.length()).map { i ->
            val o = hotspotsArr.getJSONObject(i)
            HotspotEntity(
                sceneId = o.getLong("sceneId"),
                label = o.getString("label"),
                symbolName = o.optString("symbolName", "star"),
                xFraction = o.optDouble("xFraction", 0.5).toFloat(),
                yFraction = o.optDouble("yFraction", 0.5).toFloat(),
                targetType = o.optString("targetType", "SYMBOL"),
                description = o.optString("description", ""),
                contentLabel = o.optString("contentLabel", "Commentary"),
                linkedDetourId = if (o.isNull("linkedDetourId")) null else o.optLong("linkedDetourId")
            )
        }
        if (importedHotspots.isNotEmpty()) sceneDao.insertHotspots(importedHotspots)

        journalDao.clearBookmarks()
        val bookmarksArr = root.optJSONArray("bookmarks") ?: JSONArray()
        val importedBookmarks = (0 until bookmarksArr.length()).map { i ->
            val o = bookmarksArr.getJSONObject(i)
            BookmarkEntity(
                sceneId = if (o.isNull("sceneId")) null else o.optLong("sceneId"),
                detourId = if (o.isNull("detourId")) null else o.optLong("detourId"),
                referenceLabel = o.optString("referenceLabel", ""),
                title = o.optString("title", ""),
                noteExcerpt = o.optString("noteExcerpt", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }
        if (importedBookmarks.isNotEmpty()) journalDao.insertBookmarks(importedBookmarks)

        journalDao.clearNotes()
        val notesArr = root.optJSONArray("notes") ?: JSONArray()
        val importedNotes = (0 until notesArr.length()).map { i ->
            val o = notesArr.getJSONObject(i)
            NoteEntity(
                sceneId = if (o.isNull("sceneId")) null else o.optLong("sceneId"),
                detourId = if (o.isNull("detourId")) null else o.optLong("detourId"),
                referenceLabel = o.optString("referenceLabel", ""),
                body = o.optString("body", ""),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
            )
        }
        if (importedNotes.isNotEmpty()) journalDao.insertNotes(importedNotes)

        journalDao.clearProgress()
        val progArr = root.optJSONArray("progress") ?: JSONArray()
        val importedProg = (0 until progArr.length()).map { i ->
            val o = progArr.getJSONObject(i)
            SceneProgressEntity(
                sceneId = o.getLong("sceneId"),
                isCompleted = o.optBoolean("isCompleted", false),
                completedAt = if (o.isNull("completedAt")) null else o.optLong("completedAt"),
                lastScrollOffset = o.optInt("lastScrollOffset", 0),
                lastVisitedAt = o.optLong("lastVisitedAt", System.currentTimeMillis()),
                visitCount = o.optInt("visitCount", 0)
            )
        }
        if (importedProg.isNotEmpty()) journalDao.insertAllProgress(importedProg)

        "Restored ${importedScenes.size} scenes, ${importedDetours.size} detours, ${importedBookmarks.size} bookmarks, and ${importedNotes.size} notes."
    }
}
