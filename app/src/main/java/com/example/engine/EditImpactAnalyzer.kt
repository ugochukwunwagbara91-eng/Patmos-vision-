package com.example.engine

import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.SceneEntity

data class ImpactReport(
    val sceneTitle: String,
    val passageChanged: Boolean,
    val titleChanged: Boolean,
    val moodOrPaletteChanged: Boolean,
    val narrationChanged: Boolean,
    val symbolsChanged: Boolean,
    val affectedVisual: String,
    val affectedNarration: String,
    val affectedSymbols: String,
    val affectedDetours: String,
    val affectedMapLabel: String,
    val affectedTransition: String,
    val connectedScenes: String
) {
    val hasAnyImpact: Boolean
        get() = passageChanged || titleChanged || moodOrPaletteChanged || narrationChanged || symbolsChanged
}

enum class ImpactApplyOption(val label: String) {
    UPDATE_ALL("Update All"),
    REVIEW_EACH("Review Each"),
    UPDATE_SELECTED("Update Selected"),
    KEEP_EXISTING("Keep Existing"),
    VISUAL_ONLY("Regenerate Visual Only"),
    NARRATION_ONLY("Narration Only"),
    PROPHECY_ONLY("Prophecy Links Only")
}

object EditImpactAnalyzer {
    fun analyze(
        original: SceneEntity,
        updated: SceneEntity,
        hotspots: List<HotspotEntity>,
        detours: List<DetourEntity>,
        allScenes: List<SceneEntity>
    ): ImpactReport {
        val passageChanged = original.bookName != updated.bookName ||
            original.startChapter != updated.startChapter ||
            original.startVerse != updated.startVerse ||
            original.endChapter != updated.endChapter ||
            original.endVerse != updated.endVerse
        val titleChanged = original.title != updated.title
        val moodChanged = original.paletteKey != updated.paletteKey ||
            original.atmosphere != updated.atmosphere ||
            original.artworkKey != updated.artworkKey
        val narrationChanged = original.narrationDraft != updated.narrationDraft
        val symbolsChanged = original.symbols != updated.symbols

        val idx = allScenes.indexOfFirst { it.id == original.id }
        val prevTitle = if (idx > 0) allScenes[idx - 1].title else null
        val nextTitle = if (idx in 0 until allScenes.lastIndex) allScenes[idx + 1].title else null
        val connected = listOfNotNull(
            prevTitle?.let { "Prev: $it" },
            nextTitle?.let { "Next: $it" }
        ).joinToString(" • ").ifEmpty { "Standalone boundary scene" }

        return ImpactReport(
            sceneTitle = updated.title,
            passageChanged = passageChanged,
            titleChanged = titleChanged,
            moodOrPaletteChanged = moodChanged,
            narrationChanged = narrationChanged,
            symbolsChanged = symbolsChanged,
            affectedVisual = if (moodChanged || passageChanged) "Procedural visual, palette & alt-text should refresh" else "No change needed",
            affectedNarration = if (narrationChanged) "Creator narration updated (${updated.narrationDraft.length} chars)" else if (passageChanged) "Scripture passage changed — review narration draft" else "No change needed",
            affectedSymbols = if (symbolsChanged || passageChanged) "${hotspots.size} hotspot card(s) linked to symbols" else "Existing ${hotspots.size} hotspot(s) intact",
            affectedDetours = if (passageChanged) "${detours.size} attached detour(s) should verify Scripture connection" else "${detours.size} detour(s) remain anchored",
            affectedMapLabel = if (titleChanged || passageChanged) "Map node '${updated.mapLabel}' & breadcrumb updated" else "Unchanged",
            affectedTransition = if (moodChanged) "Transition '${updated.transitionType}' checked against new palette" else "Unchanged",
            connectedScenes = connected
        )
    }
}
