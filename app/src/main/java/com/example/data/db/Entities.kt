package com.example.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bible_books")
data class BibleBookEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val abbrev: String,
    val testament: String, // "OT" or "NT"
    val chapterCount: Int
)

@Entity(
    tableName = "bible_verses",
    indices = [
        Index(value = ["bookName", "chapter", "verse"], unique = true),
        Index(value = ["bookId", "chapter"])
    ]
)
data class BibleVerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Int,
    val bookName: String,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val translation: String = "KJV"
)

@Entity(
    tableName = "scenes",
    indices = [Index(value = ["orderIndex"])]
)
data class SceneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderIndex: Int,
    val title: String,
    val stageNumber: Int,
    val stageLabel: String,
    val bookName: String,
    val startChapter: Int,
    val startVerse: Int,
    val endChapter: Int,
    val endVerse: Int,
    val translation: String = "KJV",
    val summary: String,
    val creatorInstruction: String = "",
    val atmosphere: String = "Reverent",
    val mainLocation: String = "",
    val characters: String = "",
    val symbols: String = "", // comma-separated
    val paletteKey: String = "patmos",
    val visualStyleOverride: String = "", // empty = follow global style
    val cameraDirection: String = "Slow reverent push-in",
    val movementStyle: String = "Gentle drift with drifting light particles",
    val interactionInstructions: String = "Tap glowing symbols or walk forward along the pilgrimage path.",
    val narrationDraft: String = "",
    val narrationStyle: String = "Solemn and meditative",
    val durationSeconds: Int = 90,
    val transitionType: String = "Cross-dissolve through light",
    val artworkKey: String = "PROCEDURAL",
    val isProceduralVisual: Boolean = true,
    val visualPromptText: String = "",
    val status: String = "Published",
    val versionNumber: Int = 1,
    val altText: String = "",
    val accessibilityDescription: String = "",
    val contentWarning: String = "",
    val mapLabel: String = "",
    val prophecyPrefs: String = "Direct quotations, shared imagery, OT prophets",
    val isTransitionScene: Boolean = false,
    val customTransitionText: String = "",
    val mapXFraction: Float = 0.5f,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun referenceLabel(): String {
        return if (startChapter == endChapter) {
            if (startVerse == endVerse) "$bookName $startChapter:$startVerse"
            else "$bookName $startChapter:$startVerse–$endVerse"
        } else {
            "$bookName $startChapter:$startVerse–$endChapter:$endVerse"
        }
    }

    fun symbolList(): List<String> =
        symbols.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun characterList(): List<String> =
        characters.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(
    tableName = "hotspots",
    indices = [Index(value = ["sceneId"])]
)
data class HotspotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sceneId: Long,
    val label: String,
    val symbolName: String,
    val xFraction: Float,
    val yFraction: Float,
    val targetType: String = "SYMBOL", // SYMBOL, DETOUR, NOTE, INFO, PATH
    val description: String,
    val contentLabel: String = "Commentary",
    val linkedDetourId: Long? = null
)

@Entity(
    tableName = "detours",
    indices = [Index(value = ["returnSceneId"])]
)
data class DetourEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val returnSceneId: Long,
    val title: String,
    val prophetName: String,
    val setting: String,
    val bookName: String,
    val startChapter: Int,
    val startVerse: Int,
    val endChapter: Int,
    val endVerse: Int,
    val visualEnvironment: String,
    val paletteKey: String = "throne",
    val artworkKey: String = "PROCEDURAL",
    val description: String,
    val symbols: String,
    val narration: String,
    val connectionExplanation: String,
    val connectionLabel: String = "Shared Imagery",
    val portalType: String = "Doorway of Light",
    val entryTransition: String = "Step through light",
    val returnTransition: String = "Return to Patmos",
    val durationSeconds: Int = 75,
    val altText: String = "",
    val status: String = "Published",
    val orderInScene: Int = 0,
    val sourceConnectionId: Long? = null
) {
    fun referenceLabel(): String {
        return if (startChapter == endChapter) {
            if (startVerse == endVerse) "$bookName $startChapter:$startVerse"
            else "$bookName $startChapter:$startVerse–$endVerse"
        } else {
            "$bookName $startChapter:$startVerse–$endChapter:$endVerse"
        }
    }
}

@Entity(
    tableName = "cross_references",
    indices = [Index(value = ["sourceBook", "sourceChapter"])]
)
data class CrossReferenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceBook: String,
    val sourceChapter: Int,
    val sourceStartVerse: Int,
    val sourceEndVerse: Int,
    val targetBook: String,
    val targetChapter: Int,
    val targetStartVerse: Int,
    val targetEndVerse: Int,
    val connectionType: String,
    val label: String,
    val confidence: String, // High, Medium, Exploratory
    val explanation: String,
    val sourceNote: String,
    val prophetName: String,
    val suggestedPortalType: String,
    val sharedSymbols: String,
    val reviewStatus: String = "Pending" // Pending, Accepted, Rejected, Saved
) {
    fun sourceRefLabel(): String =
        if (sourceStartVerse == sourceEndVerse) "$sourceBook $sourceChapter:$sourceStartVerse"
        else "$sourceBook $sourceChapter:$sourceStartVerse–$sourceEndVerse"

    fun targetRefLabel(): String =
        if (targetStartVerse == targetEndVerse) "$targetBook $targetChapter:$targetStartVerse"
        else "$targetBook $targetChapter:$targetStartVerse–$targetEndVerse"
}

@Entity(
    tableName = "scene_versions",
    indices = [Index(value = ["sceneId"])]
)
data class SceneVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sceneId: Long,
    val versionNumber: Int,
    val status: String,
    val snapshotJson: String,
    val note: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scene_progress")
data class SceneProgressEntity(
    @PrimaryKey val sceneId: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val lastScrollOffset: Int = 0,
    val lastVisitedAt: Long = System.currentTimeMillis(),
    val visitCount: Int = 0
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["sceneId"])]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sceneId: Long?,
    val detourId: Long? = null,
    val referenceLabel: String,
    val title: String,
    val noteExcerpt: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "notes",
    indices = [Index(value = ["sceneId"])]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sceneId: Long?,
    val detourId: Long? = null,
    val referenceLabel: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journey_meta")
data class JourneyMetaEntity(
    @PrimaryKey val id: Int = 1,
    val bibleTranslation: String = "KJV (King James Version — Public Domain)",
    val bibleBooksCount: Int = 0,
    val bibleChaptersCount: Int = 0,
    val bibleVersesCount: Int = 0,
    val bibleVerified: Boolean = false,
    val verificationReportJson: String = "[]",
    val lastSceneId: Long? = null,
    val lastDetourId: Long? = null,
    val lastMode: String = "WALK",
    val weeklyGoalScenes: Int = 5,
    val seededVersion: Int = 0
)
