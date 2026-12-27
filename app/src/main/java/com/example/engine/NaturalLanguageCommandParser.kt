package com.example.engine

import com.example.data.db.SceneEntity

sealed class CreatorCommandPreview {
    abstract val rawCommand: String
    abstract val summary: String

    data class MoveScene(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val targetBeforeSceneId: Long
    ) : CreatorCommandPreview()

    data class AddDetour(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val targetBook: String,
        val targetChapter: Int,
        val targetStartVerse: Int,
        val targetEndVerse: Int,
        val prophetName: String
    ) : CreatorCommandPreview()

    data class UpdateMoodPalette(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val newAtmosphere: String,
        val newPaletteKey: String,
        val newArtworkKey: String? = null
    ) : CreatorCommandPreview()

    data class SplitScene(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val parts: Int
    ) : CreatorCommandPreview()

    data class ConnectProphets(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val prophetKeywords: List<String>
    ) : CreatorCommandPreview()

    data class RenameScene(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val newTitle: String
    ) : CreatorCommandPreview()

    data class SetStatus(
        override val rawCommand: String,
        override val summary: String,
        val sceneId: Long,
        val newStatus: String
    ) : CreatorCommandPreview()

    data class Unrecognized(
        override val rawCommand: String,
        override val summary: String
    ) : CreatorCommandPreview()
}

/**
 * Honest local keyword/regex parser for Creator Mode commands.
 * Never fakes understanding — if a command is unrecognized, returns Unrecognized.
 */
object NaturalLanguageCommandParser {

    private val numberWords = mapOf(
        "two" to 2, "2" to 2, "three" to 3, "3" to 3, "four" to 4, "4" to 4
    )

    private val prophetBooks = listOf(
        "Genesis", "Exodus", "Psalms", "Isaiah", "Jeremiah", "Ezekiel", "Daniel", "Joel", "Zechariah", "Matthew"
    )

    fun parse(
        input: String,
        scenes: List<SceneEntity>,
        selectedScene: SceneEntity?
    ): CreatorCommandPreview {
        val raw = input.trim()
        val lower = raw.lowercase()
        if (raw.isBlank()) {
            return CreatorCommandPreview.Unrecognized(raw, "Enter a creator command to preview changes.")
        }

        // 1. "Move Revelation 12 before Revelation 6"
        val moveRegex = Regex("""move\s+(?:revelation|rev\.?)\s*(\d+)\s+before\s+(?:revelation|rev\.?)\s*(\d+)""", RegexOption.IGNORE_CASE)
        moveRegex.find(raw)?.let { m ->
            val srcCh = m.groupValues[1].toIntOrNull()
            val dstCh = m.groupValues[2].toIntOrNull()
            val srcScene = scenes.firstOrNull { it.bookName.equals("Revelation", true) && srcCh != null && srcCh in it.startChapter..it.endChapter }
            val dstScene = scenes.firstOrNull { it.bookName.equals("Revelation", true) && dstCh != null && dstCh in it.startChapter..it.endChapter }
            if (srcScene != null && dstScene != null && srcScene.id != dstScene.id) {
                return CreatorCommandPreview.MoveScene(
                    rawCommand = raw,
                    summary = "Reorder '${srcScene.title}' (${srcScene.referenceLabel()}) immediately before '${dstScene.title}' (${dstScene.referenceLabel()}). Official creator order will be saved in Room.",
                    sceneId = srcScene.id,
                    targetBeforeSceneId = dstScene.id
                )
            }
            return CreatorCommandPreview.Unrecognized(
                raw,
                "Could not locate both Revelation chapters in your current journey order."
            )
        }

        // 2. "Add Daniel 7 as detour here"
        val detourRegex = Regex("""add\s+([1-3]?\s?[a-z]+)\s+(\d+)(?::(\d+)(?:[-–](\d+))?)?\s+as\s+(?:a\s+)?detour""", RegexOption.IGNORE_CASE)
        detourRegex.find(raw)?.let { m ->
            val targetScene = selectedScene ?: scenes.firstOrNull()
            val bookRaw = m.groupValues[1].trim()
            val matchedBook = prophetBooks.firstOrNull { it.equals(bookRaw, true) } ?: bookRaw.replaceFirstChar { it.uppercase() }
            val ch = m.groupValues[2].toIntOrNull() ?: 1
            val vStart = m.groupValues[3].toIntOrNull() ?: 1
            val vEnd = m.groupValues[4].toIntOrNull() ?: if (m.groupValues[3].isNotEmpty()) vStart else 14
            if (targetScene != null) {
                return CreatorCommandPreview.AddDetour(
                    rawCommand = raw,
                    summary = "Create a prophetic detour draft pointing to $matchedBook $ch:$vStart–$vEnd attached to '${targetScene.title}'.",
                    sceneId = targetScene.id,
                    targetBook = matchedBook,
                    targetChapter = ch,
                    targetStartVerse = vStart,
                    targetEndVerse = vEnd,
                    prophetName = matchedBook
                )
            }
        }

        // 3. "Split this passage into three scenes"
        val splitRegex = Regex("""split\s+.*?\b(two|three|four|2|3|4)\b\s+scene""", RegexOption.IGNORE_CASE)
        splitRegex.find(raw)?.let { m ->
            val count = numberWords[m.groupValues[1].lowercase()] ?: 2
            val targetScene = selectedScene ?: scenes.firstOrNull()
            if (targetScene != null) {
                return CreatorCommandPreview.SplitScene(
                    rawCommand = raw,
                    summary = "Split '${targetScene.title}' (${targetScene.referenceLabel()}) into $count sequential scenes in your creator order.",
                    sceneId = targetScene.id,
                    parts = count
                )
            }
        }

        // 4. "Connect to Isaiah and Ezekiel"
        if (lower.startsWith("connect to") || lower.contains("connect with")) {
            val found = prophetBooks.filter { lower.contains(it.lowercase()) }
            val targetScene = selectedScene ?: scenes.firstOrNull()
            if (found.isNotEmpty() && targetScene != null) {
                return CreatorCommandPreview.ConnectProphets(
                    rawCommand = raw,
                    summary = "Search the curated offline cross-reference database for connections between '${targetScene.title}' and ${found.joinToString(", ")}.",
                    sceneId = targetScene.id,
                    prophetKeywords = found
                )
            }
        }

        // 5. "Show New Jerusalem at sunrise" / "Make this scene more peaceful"
        if (lower.contains("new jerusalem") && (lower.contains("sunrise") || lower.contains("dawn") || lower.contains("morning"))) {
            val target = scenes.firstOrNull { it.title.contains("New Jerusalem", true) || it.stageLabel.contains("New Jerusalem", true) }
            if (target != null) {
                return CreatorCommandPreview.UpdateMoodPalette(
                    rawCommand = raw,
                    summary = "Update '${target.title}' to 'Sunrise of Pearl & Gold' palette with warm luminous morning atmosphere.",
                    sceneId = target.id,
                    newAtmosphere = "Luminous sunrise welcome and tranquil hope",
                    newPaletteKey = "new_jerusalem",
                    newArtworkKey = "NEW_JERUSALEM"
                )
            }
        }

        if (lower.contains("make this scene") || lower.contains("make scene") || lower.contains("more peaceful") || lower.contains("more dramatic")) {
            val target = selectedScene ?: scenes.firstOrNull()
            if (target != null) {
                return when {
                    lower.contains("peaceful") || lower.contains("calm") || lower.contains("serene") ->
                        CreatorCommandPreview.UpdateMoodPalette(
                            raw, "Shift '${target.title}' to tranquil turquoise-and-pearl atmosphere ('Crystal & Living Water' palette).",
                            target.id, "Deep serene peace and quiet contemplation", "new_creation"
                        )
                    lower.contains("sunrise") || lower.contains("dawn") || lower.contains("bright") || lower.contains("hopeful") ->
                        CreatorCommandPreview.UpdateMoodPalette(
                            raw, "Shift '${target.title}' to golden morning atmosphere ('Sunrise of Pearl & Gold' palette).",
                            target.id, "Warm golden sunrise and renewed hope", "new_jerusalem"
                        )
                    lower.contains("dramatic") || lower.contains("storm") || lower.contains("solemn") ->
                        CreatorCommandPreview.UpdateMoodPalette(
                            raw, "Shift '${target.title}' to solemn bronze-and-ash storm atmosphere ('Bronze & Ash Storm' palette).",
                            target.id, "Solemn prophetic majesty and storm light", "judgment"
                        )
                    lower.contains("gold") || lower.contains("heavenly") || lower.contains("glorious") ->
                        CreatorCommandPreview.UpdateMoodPalette(
                            raw, "Shift '${target.title}' to radiant throne light ('Heavenly Throne' palette).",
                            target.id, "Radiant heavenly glory and reverence", "throne"
                        )
                    else -> CreatorCommandPreview.Unrecognized(
                        raw, "Supported moods: peaceful, sunrise, brighter, dramatic, stormy, golden, heavenly."
                    )
                }
            }
        }

        // 6. "Rename scene to ..."
        val renameRegex = Regex("""rename\s+(?:this\s+)?scene\s+to\s+(.+)""", RegexOption.IGNORE_CASE)
        renameRegex.find(raw)?.let { m ->
            val newTitle = m.groupValues[1].trim().trim('"', '\'')
            val target = selectedScene ?: scenes.firstOrNull()
            if (newTitle.isNotEmpty() && target != null) {
                return CreatorCommandPreview.RenameScene(
                    raw, "Rename '${target.title}' to '$newTitle'.", target.id, newTitle
                )
            }
        }

        // 7. "Set status to Approved"
        val statusRegex = Regex("""(?:set\s+status\s+to|mark\s+as)\s+(draft|auto-generated|creator-edited|approved|published|archived)""", RegexOption.IGNORE_CASE)
        statusRegex.find(raw)?.let { m ->
            val st = m.groupValues[1].replaceFirstChar { it.uppercase() }
            val target = selectedScene ?: scenes.firstOrNull()
            if (target != null) {
                return CreatorCommandPreview.SetStatus(
                    raw, "Change status of '${target.title}' to '$st' (version snapshot preserved).", target.id, st
                )
            }
        }

        return CreatorCommandPreview.Unrecognized(
            rawCommand = raw,
            summary = "Command not understood. This offline parser only supports explicit rules such as:\n• \"Move Revelation 12 before Revelation 6\"\n• \"Add Daniel 7 as detour here\"\n• \"Make this scene more peaceful\"\n• \"Split this passage into three scenes\"\n• \"Connect to Isaiah and Ezekiel\"\n• \"Show New Jerusalem at sunrise\""
        )
    }
}
