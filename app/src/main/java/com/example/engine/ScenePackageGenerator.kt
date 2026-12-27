package com.example.engine

import com.example.data.db.BibleVerseEntity
import com.example.data.db.CrossReferenceEntity
import com.example.data.db.SceneEntity

data class AutoScenePackage(
    val sceneTitle: String,
    val summary: String,
    val visualConcept: String,
    val environment: String,
    val characters: String,
    val symbols: String,
    val paletteKey: String,
    val artworkKey: String,
    val isProceduralVisual: Boolean,
    val cameraMovement: String,
    val userMovement: String,
    val hotspotsDescription: List<Triple<String, String, String>>, // label, symbol, desc
    val transition: String,
    val scriptureDisplayConfig: String,
    val narrationDraft: String,
    val ambientDirection: String,
    val visualPromptText: String,
    val altText: String,
    val relatedProphecyHints: List<String>,
    val detourSuggestions: List<String>,
    val mapLabel: String,
    val accessibilityDescription: String,
    val contentWarning: String
)

/**
 * Honest offline rule-based scene package generator driven by bundled KJV text,
 * curated symbols lexicon, and structured templates. Does NOT call cloud AI.
 */
object ScenePackageGenerator {

    private val symbolLexicon: List<Pair<String, String>> = listOf(
        "throne" to "Throne",
        "rainbow" to "Emerald Rainbow",
        "lamp" to "Golden Lampstand",
        "candlestick" to "Golden Lampstand",
        "scroll" to "Sealed Scroll",
        "book" to "Book / Scroll",
        "seal" to "Seven Seals",
        "lamb" to "The Lamb",
        "lion" to "Lion of Judah",
        "horse" to "Colored Horse",
        "trumpet" to "Trumpet",
        "altar" to "Golden Altar",
        "incense" to "Incense Prayers",
        "olive" to "Olive Tree",
        "woman" to "Woman Clothed with Sun",
        "dragon" to "Ancient Serpent / Dragon",
        "beast" to "Beast from the Sea",
        "sickle" to "Harvest Sickle",
        "vial" to "Golden Bowl",
        "babylon" to "Fallen Babylon",
        "millstone" to "Millstone",
        "crown" to "Royal Crown",
        "gate" to "Open Gate",
        "pearl" to "Gate of Pearl",
        "river" to "River of Life",
        "tree of life" to "Tree of Life",
        "sea" to "Sea / Waters",
        "star" to "Star",
        "key" to "Key",
        "door" to "Open Door"
    )

    private val characterLexicon: List<Pair<String, String>> = listOf(
        "john" to "John the Apostle",
        "jesus" to "Jesus Christ",
        "lamb" to "The Lamb",
        "son of man" to "One like the Son of Man",
        "angel" to "Angel Messenger",
        "elder" to "Twenty-Four Elders",
        "michael" to "Michael",
        "isaiah" to "Isaiah",
        "ezekiel" to "Ezekiel",
        "daniel" to "Daniel",
        "zechariah" to "Zechariah",
        "witness" to "Two Witnesses",
        "bride" to "The Bride"
    )

    fun generate(
        scene: SceneEntity,
        verses: List<BibleVerseEntity>,
        crossRefs: List<CrossReferenceEntity>
    ): AutoScenePackage {
        val combinedText = verses.joinToString(" ") { it.text }.lowercase()

        val foundSymbols = symbolLexicon
            .filter { (kw, _) -> combinedText.contains(kw) }
            .map { it.second }
            .distinct()
            .take(6)
            .ifEmpty { listOf("Open Scroll", "Light Ray", "Pilgrimage Path") }

        val foundChars = characterLexicon
            .filter { (kw, _) -> combinedText.contains(kw) }
            .map { it.second }
            .distinct()
            .take(5)
            .ifEmpty { listOf("Pilgrim Witness") }

        val (paletteKey, artKey, isProc, env, mood) = when {
            combinedText.contains("new jerusalem") || combinedText.contains("river of water of life") ->
                Tuple5("new_jerusalem", "NEW_JERUSALEM", false, "Radiant crystal city and river garden at sunrise", "Luminous peace and restoration")
            combinedText.contains("new heaven") || combinedText.contains("wipe away all tears") ->
                Tuple5("new_creation", "PROCEDURAL", true, "Crystal horizon opening into turquoise dawn", "Fresh hope and tender renewal")
            combinedText.contains("throne") && combinedText.contains("glass") ->
                Tuple5("throne", "THRONE", false, "Heavenly sanctuary above the mirror-like sea of glass", "Transcendent worship and awe")
            combinedText.contains("babylon") || combinedText.contains("scarlet") ->
                Tuple5("babylon", "PROCEDURAL", true, "Distant gilded towers fading into scarlet dusk and smoke", "Sober discernment")
            combinedText.contains("trumpet") || combinedText.contains("vial") || combinedText.contains("woe") || combinedText.contains("horse") ->
                Tuple5("judgment", "JUDGMENT", false, "Ancient mountain ridges under bronze and muted crimson storm clouds", "Solemn prophetic warning")
            combinedText.contains("candlestick") || combinedText.contains("lamp") ->
                Tuple5("lampstands", "PROCEDURAL", true, "Warm bronze-and-gold sanctuary bathed in glowing lamp flames", "Reverent illumination")
            combinedText.contains("patmos") || combinedText.contains("isle") ->
                Tuple5("patmos", "PATMOS", false, "Moonlit limestone cliffs overlooking the dark Aegean sea", "Quiet exile turning to vision")
            else ->
                Tuple5("violet_dawn", "PROCEDURAL", true, "Contemplative twilight horizon pierced by antique gold rays", "Reverent reflection")
        }

        val warning = when {
            combinedText.contains("death") || combinedText.contains("blood") || combinedText.contains("war") || combinedText.contains("plague") ->
                "Contains solemn biblical imagery of conflict or judgment; portray symbolically without graphic detail."
            else -> ""
        }

        val firstSentence = verses.firstOrNull()?.text?.take(140)?.trimEnd(',', ';', ' ').orEmpty()
        val refLabel = scene.referenceLabel()
        val title = if (scene.title.isBlank() || scene.title.startsWith("New Scene")) {
            "${foundSymbols.first()} — $refLabel"
        } else scene.title

        val summary = "Generated draft for $refLabel (${verses.size} KJV verses). Anchored in ${foundSymbols.take(3).joinToString(", ")} with mood: $mood." +
            if (firstSentence.isNotEmpty()) " Opens with: \"$firstSentence…\"" else ""

        val hotspots = foundSymbols.take(3).map { sym ->
            Triple(
                sym,
                sym.lowercase(),
                "Auto Suggestion: Reflect on how \"$sym\" carries meaning across $refLabel and earlier prophetic Scripture."
            )
        }

        val narration = "Walk slowly into $refLabel. Notice ${foundSymbols.take(2).joinToString(" and ").lowercase()} standing before you. Pause, read the Scripture verbatim, and listen for the promise echoing from the prophets."

        val visualPrompt = "Reverent classical sacred painting, $env, featuring ${foundSymbols.joinToString(", ")}, color palette inspired by $paletteKey, museum oil texture, no text, no gore, no cartoon style."
        val alt = "$env. Key symbols: ${foundSymbols.joinToString(", ")}."
        val access = "Visual mode: ${if (isProc) "Procedural Visual" else "Bundled Sacred Painting"}. Palette: $paletteKey. Atmosphere: $mood. Reading reference: $refLabel."

        return AutoScenePackage(
            sceneTitle = title,
            summary = summary,
            visualConcept = "$mood — ${if (isProc) "Procedural layered Compose art" else "Bundled sacred artwork with live light layers"}",
            environment = env,
            characters = foundChars.joinToString(", "),
            symbols = foundSymbols.joinToString(", "),
            paletteKey = paletteKey,
            artworkKey = artKey,
            isProceduralVisual = isProc,
            cameraMovement = "Slow reverent push-in toward primary light source",
            userMovement = "Tap symbols for commentary, enter prophet detours, or Walk Forward",
            hotspotsDescription = hotspots,
            transition = "Soft cross-dissolve through golden mist",
            scriptureDisplayConfig = "Collapsible translucent parchment-dark card, serif reading font, verse numbers highlighted in gold",
            narrationDraft = narration,
            ambientDirection = "Visual ambience only (light rays, particles, gentle shimmer — no bundled audio tracks)",
            visualPromptText = visualPrompt,
            altText = alt,
            relatedProphecyHints = crossRefs.map { "${it.targetRefLabel()} (${it.label})" },
            detourSuggestions = crossRefs.map { "Enter ${it.prophetName}'s vision at ${it.targetRefLabel()}" },
            mapLabel = "${scene.stageNumber}. ${title.take(16)}",
            accessibilityDescription = access,
            contentWarning = warning
        )
    }

    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
}
