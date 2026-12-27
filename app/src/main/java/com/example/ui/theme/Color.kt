package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Primary reverent pilgrimage palette — Midnight, Charcoal, Antique Gold, Bronze, Warm White
val MidnightVoid = Color(0xFF070B14)
val MidnightDeep = Color(0xFF0B111E)
val MidnightSurface = Color(0xFF121A2B)
val MidnightSurfaceHigh = Color(0xFF1A253B)
val MidnightOutline = Color(0xFF2D3C59)

val CharcoalDeep = Color(0xFF121316)
val CharcoalSurface = Color(0xFF1C1E23)
val CharcoalSurfaceHigh = Color(0xFF282B32)

val AntiqueGold = Color(0xFFE5B95C)
val RadiantGold = Color(0xFFF3D284)
val DeepBronze = Color(0xFFB57C3A)
val BurnishedBronze = Color(0xFF8C5A28)

val WarmWhite = Color(0xFFFBF6E8)
val ParchmentWhite = Color(0xFFEDE4CE)
val SilverMist = Color(0xFFC4CCD9)
val AshMuted = Color(0xFF8B95A7)

val SacredCrimson = Color(0xFFB83A44)
val JudgmentCrimson = Color(0xFF8E2430)
val CelestialAzure = Color(0xFF4F8CC9)
val LivingTurquoise = Color(0xFF47C1B8)
val EmeraldRainbow = Color(0xFF3FA88C)
val SoftViolet = Color(0xFF9E84C9)
val RadiantSilver = Color(0xFFDCE3EE)
val AmberLantern = Color(0xFFE8A24A)

// Palette presets for scenes & detours (used by ProceduralSceneVisual & Visual Bible)
data class ScenePalette(
    val key: String,
    val label: String,
    val skyTop: Color,
    val skyMid: Color,
    val horizon: Color,
    val accent: Color,
    val secondary: Color,
    val ground: Color
)

object ScenePalettes {
    val PATMOS_MOONLIGHT = ScenePalette(
        key = "patmos",
        label = "Patmos Moonlight",
        skyTop = Color(0xFF050A15),
        skyMid = Color(0xFF10203A),
        horizon = Color(0xFF294162),
        accent = Color(0xFFE9C46A),
        secondary = Color(0xFFC8D6E8),
        ground = Color(0xFF090F1B)
    )
    val SEVEN_LAMPSTANDS = ScenePalette(
        key = "lampstands",
        label = "Bronze & Gold",
        skyTop = Color(0xFF120C0A),
        skyMid = Color(0xFF2D1C14),
        horizon = Color(0xFF6B4323),
        accent = Color(0xFFF5C96A),
        secondary = Color(0xFFFBF2DC),
        ground = Color(0xFF140D09)
    )
    val HEAVENLY_THRONE = ScenePalette(
        key = "throne",
        label = "Heavenly Throne",
        skyTop = Color(0xFF0D2142),
        skyMid = Color(0xFF225082),
        horizon = Color(0xFF53A8A3),
        accent = Color(0xFFF8E19A),
        secondary = Color(0xFFFFFFFF),
        ground = Color(0xFF0C1D33)
    )
    val JUDGMENT_STORM = ScenePalette(
        key = "judgment",
        label = "Bronze & Ash Storm",
        skyTop = Color(0xFF121014),
        skyMid = Color(0xFF332024),
        horizon = Color(0xFF8C442E),
        accent = Color(0xFFE08C45),
        secondary = Color(0xFFC94F4F),
        ground = Color(0xFF141010)
    )
    val BABYLON_SCARLET = ScenePalette(
        key = "babylon",
        label = "Scarlet & Smoke",
        skyTop = Color(0xFF16090C),
        skyMid = Color(0xFF3B121B),
        horizon = Color(0xFF7A262A),
        accent = Color(0xFFE5B153),
        secondary = Color(0xFFC83E4D),
        ground = Color(0xFF12090A)
    )
    val SOFT_VIOLET_SEAL = ScenePalette(
        key = "violet_dawn",
        label = "Violet & Silver",
        skyTop = Color(0xFF141028),
        skyMid = Color(0xFF2D2450),
        horizon = Color(0xFF5F4D87),
        accent = Color(0xFFE7D095),
        secondary = Color(0xFFD5DCF0),
        ground = Color(0xFF0E0B1A)
    )
    val WITNESS_EMBERS = ScenePalette(
        key = "witness",
        label = "Olive & Ember",
        skyTop = Color(0xFF101319),
        skyMid = Color(0xFF262A33),
        horizon = Color(0xFF5C4B33),
        accent = Color(0xFFF0B45A),
        secondary = Color(0xFF7AA384),
        ground = Color(0xFF0E1014)
    )
    val NEW_CREATION = ScenePalette(
        key = "new_creation",
        label = "Crystal & Living Water",
        skyTop = Color(0xFF1A2945),
        skyMid = Color(0xFF2C6E7C),
        horizon = Color(0xFF80C7B5),
        accent = Color(0xFFF8E7B2),
        secondary = Color(0xFFFFFFFF),
        ground = Color(0xFF0D282C)
    )
    val NEW_JERUSALEM_SUNRISE = ScenePalette(
        key = "new_jerusalem",
        label = "Sunrise of Pearl & Gold",
        skyTop = Color(0xFF322A4E),
        skyMid = Color(0xFF785F78),
        horizon = Color(0xFFF0C489),
        accent = Color(0xFFFFF4D2),
        secondary = Color(0xFF47C1B8),
        ground = Color(0xFF0F2D35)
    )

    val all: List<ScenePalette> = listOf(
        PATMOS_MOONLIGHT,
        SEVEN_LAMPSTANDS,
        HEAVENLY_THRONE,
        JUDGMENT_STORM,
        BABYLON_SCARLET,
        SOFT_VIOLET_SEAL,
        WITNESS_EMBERS,
        NEW_CREATION,
        NEW_JERUSALEM_SUNRISE
    )

    fun byKey(key: String): ScenePalette =
        all.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PATMOS_MOONLIGHT
}
