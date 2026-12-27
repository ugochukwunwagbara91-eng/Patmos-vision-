package com.example.engine

import com.example.data.db.CrossReferenceEntity
import com.example.data.db.SceneEntity

/**
 * Curated offline prophecy discovery engine. Searches bundled Room cross-references
 * only — never invents references or presents debated views as fact.
 */
object ProphecyDiscoveryEngine {

    fun discoverForScene(
        scene: SceneEntity,
        allRefs: List<CrossReferenceEntity>
    ): List<CrossReferenceEntity> {
        val sceneSymbols = scene.symbolList().map { it.lowercase() }

        return allRefs
            .filter { ref ->
                val chapterOverlap = ref.sourceBook.equals(scene.bookName, ignoreCase = true) &&
                    ref.sourceChapter in scene.startChapter..scene.endChapter
                val symbolOverlap = sceneSymbols.any { sym ->
                    sym.length >= 3 && ref.sharedSymbols.lowercase().contains(sym)
                }
                chapterOverlap || symbolOverlap
            }
            .sortedByDescending { ref ->
                var score = 0
                if (ref.sourceBook.equals(scene.bookName, true) && ref.sourceChapter in scene.startChapter..scene.endChapter) score += 10
                if (ref.connectionType.equals("Direct Quotation", true)) score += 6
                if (ref.connectionType.equals("Strong Textual", true)) score += 4
                if (ref.confidence.equals("High", true)) score += 3
                val matchedSymbols = sceneSymbols.count { sym ->
                    sym.length >= 3 && ref.sharedSymbols.lowercase().contains(sym)
                }
                score + matchedSymbols
            }
    }
}
