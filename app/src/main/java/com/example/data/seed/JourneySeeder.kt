package com.example.data.seed

import com.example.data.db.JourneyMetaEntity
import com.example.data.db.PatmosDatabase
import com.example.data.db.SceneVersionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Seeds the complete 64-scene Revelation pilgrimage (Revelation 1:1–22:21) into Room.
 * Automatically upgrades earlier installs (seededVersion < 2, e.g. the old 22-scene set)
 * while preserving the loaded KJV Bible, user notes, and bookmarks.
 */
class JourneySeeder(private val database: PatmosDatabase) {

    companion object {
        const val CURRENT_SEED_VERSION = 2
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        val sceneDao = database.sceneDao()
        val detourDao = database.detourDao()
        val journalDao = database.journalDao()
        val metaDao = database.journeyMetaDao()

        val existingMeta = metaDao.getMeta()
        val existingCount = sceneDao.countScenes()
        if (existingCount >= 64 && (existingMeta?.seededVersion ?: 0) >= CURRENT_SEED_VERSION) {
            return@withContext
        }

        // Upgrading from the old 22-scene journey (or fresh install): replace seeded tables cleanly.
        if (existingCount > 0) {
            sceneDao.clearHotspots()
            detourDao.clearDetours()
            sceneDao.clearScenes()
            journalDao.clearProgress()
        }

        val defs = (revelationScenesPart1() + revelationScenesPart2()).sortedBy { it.key }
        val insertedSceneIds = mutableMapOf<Int, Long>()

        defs.forEachIndexed { idx, def ->
            val sceneId = sceneDao.insertScene(
                def.scene.copy(orderIndex = idx)
            )
            insertedSceneIds[def.key] = sceneId

            val snapshot = JSONObject().apply {
                put("title", def.scene.title)
                put("bookName", def.scene.bookName)
                put("startChapter", def.scene.startChapter)
                put("startVerse", def.scene.startVerse)
                put("endChapter", def.scene.endChapter)
                put("endVerse", def.scene.endVerse)
                put("summary", def.scene.summary)
                put("narrationDraft", def.scene.narrationDraft)
                put("paletteKey", def.scene.paletteKey)
                put("artworkKey", def.scene.artworkKey)
            }.toString()
            sceneDao.insertVersion(
                SceneVersionEntity(
                    sceneId = sceneId,
                    versionNumber = 1,
                    status = "Published",
                    snapshotJson = snapshot,
                    note = "Seeded 64-scene Revelation pilgrimage (v$CURRENT_SEED_VERSION)"
                )
            )

            val firstDetourId = def.detours.mapIndexed { dIdx, d ->
                detourDao.insertDetour(
                    d.copy(returnSceneId = sceneId, orderInScene = dIdx)
                )
            }.firstOrNull()

            def.hotspots.forEach { h ->
                val linkedId = if (h.targetType == "DETOUR") firstDetourId else null
                sceneDao.insertHotspot(
                    h.copy(sceneId = sceneId, linkedDetourId = linkedId)
                )
            }
        }

        val firstSceneId = insertedSceneIds[1]
        val meta = existingMeta ?: JourneyMetaEntity()
        metaDao.upsertMeta(
            meta.copy(
                lastSceneId = firstSceneId,
                lastDetourId = null,
                seededVersion = CURRENT_SEED_VERSION
            )
        )
    }
}
