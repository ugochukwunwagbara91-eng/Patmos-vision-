package com.example.data.seed

import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.SceneEntity

/**
 * Shared seed model for the complete 64-scene Revelation pilgrimage.
 * Artwork keys use "asset:scenes/<exact_filename>.webp" so Coil loads them directly
 * from app/src/main/assets/scenes/ with exact filenames preserved (including hyphens).
 */
data class SeedSceneDef(
    val key: Int,
    val scene: SceneEntity,
    val hotspots: List<HotspotEntity>,
    val detours: List<DetourEntity> = emptyList()
)

internal fun revAssetKey(filename: String): String = "asset:scenes/$filename"

internal fun revScene(
    key: Int,
    filename: String,
    stageNumber: Int,
    stageLabel: String,
    chapter: Int,
    startVerse: Int,
    endVerse: Int,
    title: String,
    summary: String,
    narration: String,
    atmosphere: String,
    location: String,
    characters: String,
    symbols: String,
    paletteKey: String,
    movementStyle: String,
    altText: String,
    contentWarning: String = ""
): SceneEntity = SceneEntity(
    orderIndex = key - 1,
    title = title,
    stageNumber = stageNumber,
    stageLabel = stageLabel,
    bookName = "Revelation",
    startChapter = chapter,
    startVerse = startVerse,
    endChapter = chapter,
    endVerse = endVerse,
    translation = "KJV",
    summary = summary,
    atmosphere = atmosphere,
    mainLocation = location,
    characters = characters,
    symbols = symbols,
    paletteKey = paletteKey,
    cameraDirection = "Slow Ken Burns push-in with subtle horizontal drift",
    movementStyle = movementStyle,
    interactionInstructions = "Tap glowing symbols for explanations without leaving the scene, or walk forward.",
    narrationDraft = narration,
    narrationStyle = "Solemn, warm, and meditative",
    durationSeconds = 75,
    transitionType = "Cross-dissolve through light",
    artworkKey = revAssetKey(filename),
    isProceduralVisual = false,
    status = "Published",
    versionNumber = 1,
    altText = altText,
    accessibilityDescription = altText,
    contentWarning = contentWarning,
    mapLabel = "$key. $stageLabel",
    mapXFraction = if (key == 1 || key == 64) 0.50f else if (key % 2 == 0) 0.30f else 0.70f
)

internal fun hs(
    label: String,
    symbolName: String,
    x: Float,
    y: Float,
    description: String,
    contentLabel: String = "Commentary",
    targetType: String = "SYMBOL"
): HotspotEntity = HotspotEntity(
    sceneId = 0,
    label = label,
    symbolName = symbolName,
    xFraction = x,
    yFraction = y,
    targetType = targetType,
    description = description,
    contentLabel = contentLabel
)

internal fun detourDef(
    title: String,
    prophetName: String,
    setting: String,
    bookName: String,
    startChapter: Int,
    startVerse: Int,
    endChapter: Int,
    endVerse: Int,
    paletteKey: String,
    artworkKey: String,
    description: String,
    symbols: String,
    narration: String,
    connectionExplanation: String,
    connectionLabel: String,
    portalType: String,
    altText: String
): DetourEntity = DetourEntity(
    returnSceneId = 0,
    title = title,
    prophetName = prophetName,
    setting = setting,
    bookName = bookName,
    startChapter = startChapter,
    startVerse = startVerse,
    endChapter = endChapter,
    endVerse = endVerse,
    visualEnvironment = setting,
    paletteKey = paletteKey,
    artworkKey = artworkKey,
    description = description,
    symbols = symbols,
    narration = narration,
    connectionExplanation = connectionExplanation,
    connectionLabel = connectionLabel,
    portalType = portalType,
    altText = altText
)
