package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AppMode
import com.example.data.model.VisualStyle
import com.example.ui.theme.LocalPatmosVisualConfig
import com.example.ui.theme.ScenePalette
import com.example.ui.theme.ScenePalettes
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Legacy bundled drawable lookup retained for detours & older saved scenes.
 */
fun drawableResForArtworkKey(artworkKey: String): Int? = when (artworkKey.uppercase()) {
    "PATMOS" -> R.drawable.img_scene_patmos
    "THRONE" -> R.drawable.img_scene_throne
    "JUDGMENT" -> R.drawable.img_scene_judgment
    "NEW_JERUSALEM" -> R.drawable.img_scene_new_jerusalem
    else -> null
}

/**
 * Unified Coil model lookup supporting:
 *  - "asset:scenes/<filename>.webp" -> "file:///android_asset/scenes/<filename>.webp"
 *  - Legacy keys ("PATMOS", "THRONE", "JUDGMENT", "NEW_JERUSALEM") -> R.drawable.*
 */
fun artworkModelForKey(artworkKey: String): Any? {
    val trimmed = artworkKey.trim()
    if (trimmed.startsWith("asset:", ignoreCase = true)) {
        val relativePath = trimmed.substringAfter(":").trimStart('/')
        if (relativePath.isNotEmpty()) {
            return "file:///android_asset/$relativePath"
        }
    }
    if (trimmed.startsWith("scenes/", ignoreCase = true) || trimmed.endsWith(".webp", ignoreCase = true)) {
        val relativePath = if (trimmed.startsWith("scenes/", ignoreCase = true)) trimmed else "scenes/$trimmed"
        return "file:///android_asset/$relativePath"
    }
    return drawableResForArtworkKey(trimmed)
}

enum class SceneEffectType(val token: String) {
    STARS_TWINKLE("stars_twinkle"),
    SEA_SHIMMER("sea_shimmer"),
    LAMP_FLICKER("lamp_flicker"),
    LIGHT_RAYS("light_rays"),
    SMOKE_DRIFT("smoke_drift"),
    INCENSE_PARTICLES("incense_particles"),
    DOORWAY_GLOW("doorway_glow"),
    RIVER_SHIMMER("river_shimmer");

    companion object {
        fun resolve(movementStyle: String, symbols: List<String>): Set<SceneEffectType> {
            val found = mutableSetOf<SceneEffectType>()
            val lowerMove = movementStyle.lowercase()
            entries.forEach { if (lowerMove.contains(it.token)) found.add(it) }
            if (found.isNotEmpty()) return found

            val joined = (symbols.joinToString(" ") + " " + movementStyle).lowercase()
            if (joined.contains("star") || joined.contains("night") || joined.contains("sky")) found.add(STARS_TWINKLE)
            if (joined.contains("sea") || joined.contains("wave") || joined.contains("harbor")) found.add(SEA_SHIMMER)
            if (joined.contains("lamp") || joined.contains("candle") || joined.contains("flame") || joined.contains("lantern")) found.add(LAMP_FLICKER)
            if (joined.contains("smoke") || joined.contains("storm") || joined.contains("ash") || joined.contains("cloud")) found.add(SMOKE_DRIFT)
            if (joined.contains("incense") || joined.contains("prayer") || joined.contains("censer")) found.add(INCENSE_PARTICLES)
            if (joined.contains("door") || joined.contains("gate") || joined.contains("portal") || joined.contains("ark")) found.add(DOORWAY_GLOW)
            if (joined.contains("river") || joined.contains("water") || joined.contains("spring") || joined.contains("glass")) found.add(RIVER_SHIMMER)
            found.add(LIGHT_RAYS)
            return found
        }
    }
}

/**
 * Full-screen reverent visual engine combining exact 64 bundled vertical scene paintings
 * (loaded from assets/scenes/ WebP files via Coil) with:
 *   - Slow hardware-accelerated Ken Burns zoom/pan loop
 *   - Per-scene atmospheric Canvas effects (stars, sea, lamp flicker, light rays, smoke drift,
 *     incense particles, doorway glow, river shimmer)
 *   - Smooth crossfade transitions when moving between scenes
 *   - Respects Settings > Animations (default On), Reduce Motion, and READ mode
 */
@Composable
fun ProceduralSceneVisual(
    paletteKey: String,
    artworkKey: String,
    symbols: List<String>,
    contentDescription: String,
    mode: AppMode = AppMode.WALK,
    styleOverride: String = "",
    movementStyle: String = "",
    modifier: Modifier = Modifier
) {
    val config = LocalPatmosVisualConfig.current
    val effectiveStyle = if (styleOverride.isNotBlank()) VisualStyle.fromString(styleOverride) else config.style
    val palette = remember(paletteKey) { ScenePalettes.byKey(paletteKey) }
    val effects = remember(movementStyle, symbols) { SceneEffectType.resolve(movementStyle, symbols) }
    val animate = config.animationsEnabled && !config.reduceMotion && config.ambientVisualsEnabled && mode != AppMode.READ

    val infiniteTransition = rememberInfiniteTransition(label = "scene_ambience")

    // Slow continuous phase for stars, waves, incense, smoke, and rays
    val phase by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 20000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        remember { mutableFloatStateOf(0.24f) }
    }

    // Gentle breathing pulse for lamp flicker, doorway glow, and rays
    val breathe by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0.86f,
            targetValue = 1.14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    // Slow Ken Burns zoom/pan loop (1.0 -> 1.10 scale + gentle pan, alternating per scene)
    val kbProgress by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 24000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ken_burns"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val panDir = remember(artworkKey) { if (abs(artworkKey.hashCode()) % 2 == 0) 1f else -1f }
    val kbScale = if (animate) 1f + kbProgress * 0.10f else 1f
    val kbPanXFrac = if (animate) (kbProgress - 0.5f) * 0.032f * panDir else 0f
    val kbPanYFrac = if (animate) (0.5f - kbProgress) * 0.024f else 0f

    val stars = remember(artworkKey, paletteKey) {
        val rng = Random(artworkKey.hashCode() + 17)
        List(42) {
            Triple(rng.nextFloat(), rng.nextFloat() * 0.48f, 0.9f + rng.nextFloat() * 2.2f)
        }
    }
    val motes = remember(artworkKey, paletteKey) {
        val rng = Random(artworkKey.hashCode() + 99)
        List(28) {
            Triple(rng.nextFloat(), rng.nextFloat(), 1.5f + rng.nextFloat() * 3.0f)
        }
    }
    val smokeWisps = remember(artworkKey) {
        val rng = Random(artworkKey.hashCode() + 211)
        List(5) { i ->
            Triple(i * 0.25f, 0.26f + rng.nextFloat() * 0.34f, 0.24f + rng.nextFloat() * 0.16f)
        }
    }

    val overlayAlpha = when (effectiveStyle) {
        VisualStyle.DARK_MANUSCRIPT -> 0.34f
        VisualStyle.WATERCOLOR_PROPHETIC -> 0.18f
        VisualStyle.SYMBOLIC_SURREALISM -> 0.22f
        else -> 0.12f
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Base painting with smooth crossfade and hardware-accelerated Ken Burns zoom/pan
        Crossfade(
            targetState = artworkKey,
            animationSpec = tween(durationMillis = if (animate) 650 else 0),
            label = "scene_crossfade"
        ) { currentKey ->
            val model = remember(currentKey) { artworkModelForKey(currentKey) }
            val legacyRes = remember(currentKey) { drawableResForArtworkKey(currentKey) }
            if (model != null) {
                val context = LocalContext.current
                val previewPainter = if (LocalInspectionMode.current && legacyRes != null) painterResource(legacyRes) else null
                val request = remember(context, model) {
                    ImageRequest.Builder(context)
                        .data(model)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = contentDescription,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = kbScale
                            scaleY = kbScale
                            translationX = size.width * kbPanXFrac
                            translationY = size.height * kbPanYFrac
                        }
                )
                // Gentle style atmospheric tint so all 8 Visual Styles harmonize with the artwork
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                palette.skyTop.copy(alpha = overlayAlpha + 0.18f),
                                Color.Transparent,
                                palette.ground.copy(alpha = 0.56f)
                            )
                        )
                    )
                }
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawProceduralBackdrop(palette, stars, phase, breathe, symbols, effectiveStyle)
                }
            }
        }

        // 2. Per-scene lightweight ambient effects layer (strictly behind text, hotspots, and buttons)
        if (config.animationsEnabled && config.ambientVisualsEnabled && mode != AppMode.READ) {
            val hasBitmap = remember(artworkKey) { artworkModelForKey(artworkKey) != null }
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (SceneEffectType.SMOKE_DRIFT in effects) {
                    drawSmokeDrift(palette, smokeWisps, phase)
                }
                if (SceneEffectType.STARS_TWINKLE in effects && hasBitmap) {
                    drawTwinklingStars(palette, stars, phase)
                }
                if (SceneEffectType.LIGHT_RAYS in effects) {
                    drawLightRays(palette, phase, breathe, if (hasBitmap) 0.14f else 0.22f)
                }
                if (SceneEffectType.DOORWAY_GLOW in effects) {
                    drawDoorwayGlow(palette, breathe, phase)
                }
                if (SceneEffectType.LAMP_FLICKER in effects) {
                    drawLampFlicker(palette, phase, breathe)
                }
                if (SceneEffectType.SEA_SHIMMER in effects) {
                    drawSeaShimmer(palette, phase)
                }
                if (SceneEffectType.RIVER_SHIMMER in effects) {
                    drawRiverShimmer(palette, phase, motes)
                }
                if (SceneEffectType.INCENSE_PARTICLES in effects) {
                    drawFloatingMotes(palette, motes, phase)
                }
                if (effectiveStyle == VisualStyle.DARK_MANUSCRIPT) {
                    drawManuscriptBorder(palette.accent.copy(alpha = 0.30f))
                }
            }
        }

        // 3. Soft readability vignette at top & bottom edges preserving the calm center painting
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.62f),
                    0.20f to Color.Transparent,
                    0.66f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.84f)
                )
            )
        }
    }
}

private fun DrawScope.drawTwinklingStars(
    palette: ScenePalette,
    stars: List<Triple<Float, Float, Float>>,
    phase: Float
) {
    val w = size.width
    val h = size.height
    stars.forEachIndexed { idx, (fx, fy, radius) ->
        val twinkle = 0.25f + 0.75f * ((sin((phase * 4 * PI + idx * 1.13)).toFloat() + 1f) / 2f)
        drawCircle(
            color = Color.White.copy(alpha = twinkle * 0.55f),
            radius = radius * (0.8f + twinkle * 0.35f),
            center = Offset(fx * w, fy * h)
        )
        if (idx % 6 == 0 && twinkle > 0.72f) {
            drawCircle(
                color = palette.accent.copy(alpha = (twinkle - 0.7f) * 0.65f),
                radius = radius * 3.2f,
                center = Offset(fx * w, fy * h)
            )
        }
    }
}

private fun DrawScope.drawSmokeDrift(
    palette: ScenePalette,
    wisps: List<Triple<Float, Float, Float>>,
    phase: Float
) {
    val w = size.width
    val h = size.height
    wisps.forEachIndexed { i, (baseX, baseY, halfWFrac) ->
        val dir = if (i % 2 == 0) 1f else -1f
        val xCenter = ((baseX + phase * 0.35f * dir + 2f) % 1.4f - 0.2f) * w
        val yCenter = baseY * h + sin(phase * 2 * PI + i).toFloat() * h * 0.015f
        val rw = w * halfWFrac
        val rh = h * 0.08f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.horizon.copy(alpha = 0.14f),
                    palette.secondary.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(xCenter, yCenter),
                radius = rw
            ),
            topLeft = Offset(xCenter - rw, yCenter - rh),
            size = Size(rw * 2f, rh * 2f)
        )
    }
}

private fun DrawScope.drawDoorwayGlow(
    palette: ScenePalette,
    breathe: Float,
    phase: Float
) {
    val center = Offset(size.width * 0.5f, size.height * 0.42f)
    val radius = size.width * 0.52f * breathe
    val pulse = 0.14f + 0.10f * ((sin(phase * 4 * PI).toFloat() + 1f) / 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = pulse),
                palette.accent.copy(alpha = pulse * 0.85f),
                Color.Transparent
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
}

private fun DrawScope.drawLampFlicker(
    palette: ScenePalette,
    phase: Float,
    breathe: Float
) {
    val w = size.width
    val h = size.height
    val flickerA = 0.88f + 0.12f * sin(phase * 14 * PI).toFloat()
    val flickerB = 0.90f + 0.10f * sin(phase * 18 * PI + 1.3).toFloat()
    listOf(
        Triple(0.32f, 0.48f, flickerA),
        Triple(0.68f, 0.46f, flickerB),
        Triple(0.50f, 0.36f, (flickerA + flickerB) * 0.5f)
    ).forEach { (fx, fy, f) ->
        val r = w * 0.24f * breathe * f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accent.copy(alpha = 0.17f * f),
                    palette.horizon.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(w * fx, h * fy),
                radius = r
            ),
            radius = r,
            center = Offset(w * fx, h * fy)
        )
    }
}

private fun DrawScope.drawSeaShimmer(palette: ScenePalette, phase: Float) {
    val w = size.width
    val h = size.height
    for (row in 0..8) {
        val y = h * (0.58f + row * 0.025f)
        val drift = sin(phase * 4 * PI + row * 0.9).toFloat() * 22f
        val lineW = w * (0.42f - (row % 3) * 0.08f)
        val alpha = 0.16f + 0.12f * ((cos(phase * 4 * PI + row * 1.2).toFloat() + 1f) / 2f)
        drawLine(
            color = palette.secondary.copy(alpha = alpha),
            start = Offset(w * 0.5f - lineW * 0.5f + drift, y),
            end = Offset(w * 0.5f + lineW * 0.5f + drift, y),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawRiverShimmer(
    palette: ScenePalette,
    phase: Float,
    motes: List<Triple<Float, Float, Float>>
) {
    val w = size.width
    val h = size.height
    val riverColor = Color(0xFF8CEBE4)
    motes.take(18).forEachIndexed { idx, (_, by, r) ->
        val flowY = ((by + phase * (0.55f + (idx % 3) * 0.15f)) % 0.42f) + 0.44f
        val spread = (flowY - 0.42f) * 0.85f
        val offsetX = w * 0.5f + sin(idx * 2.1 + phase * 4 * PI).toFloat() * w * spread * 0.36f
        val alpha = sin(((flowY - 0.44f) / 0.42f) * PI).toFloat().coerceIn(0f, 1f) * 0.52f
        drawLine(
            color = riverColor.copy(alpha = alpha),
            start = Offset(offsetX - r * 3.5f, flowY * h),
            end = Offset(offsetX + r * 3.5f, flowY * h),
            strokeWidth = 2.1f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawProceduralBackdrop(
    palette: ScenePalette,
    stars: List<Triple<Float, Float, Float>>,
    phase: Float,
    breathe: Float,
    symbols: List<String>,
    style: VisualStyle
) {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            0f to palette.skyTop,
            0.48f to palette.skyMid,
            0.74f to palette.horizon,
            1f to palette.ground
        )
    )

    drawTwinklingStars(palette, stars, phase)

    val glowCenter = Offset(w * 0.5f, h * 0.44f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                palette.accent.copy(alpha = 0.38f),
                palette.horizon.copy(alpha = 0.22f),
                Color.Transparent
            ),
            center = glowCenter,
            radius = w * 0.68f * breathe
        ),
        radius = w * 0.68f * breathe,
        center = glowCenter
    )

    val drift = (phase - 0.5f) * w * 0.14f
    for (i in 0..4) {
        val cx = ((i * 0.28f + 0.08f) * w + drift * (if (i % 2 == 0) 1f else -0.6f))
        val cy = h * (0.28f + (i % 3) * 0.09f)
        drawOval(
            color = palette.secondary.copy(alpha = if (style == VisualStyle.WATERCOLOR_PROPHETIC) 0.12f else 0.07f),
            topLeft = Offset(cx - w * 0.26f, cy - h * 0.03f),
            size = Size(w * 0.52f, h * 0.07f)
        )
    }

    val joined = symbols.joinToString(" ").lowercase()
    when {
        joined.contains("lamp") || joined.contains("candlestick") || joined.contains("olive") -> {
            drawLampstandMotif(Offset(w * 0.5f, h * 0.50f), w * 0.28f, palette.accent, breathe)
        }
        joined.contains("scroll") || joined.contains("book") || joined.contains("seal") -> {
            drawScrollAndSealsMotif(Offset(w * 0.5f, h * 0.46f), w * 0.22f, palette.accent, palette.secondary, phase)
        }
        joined.contains("star") && joined.contains("moon") -> {
            drawCelestialCrownMotif(Offset(w * 0.5f, h * 0.40f), w * 0.25f, palette.accent, palette.secondary, phase)
        }
        joined.contains("door") || joined.contains("gate") || joined.contains("key") -> {
            drawOpenDoorwayMotif(Offset(w * 0.5f, h * 0.52f), w * 0.22f, h * 0.26f, palette.accent, breathe)
        }
        else -> {
            drawSacredHaloMotif(Offset(w * 0.5f, h * 0.44f), w * 0.25f, palette.accent, palette.secondary, phase)
        }
    }

    val ridgePath = Path().apply {
        moveTo(0f, h * 0.72f)
        lineTo(w * 0.18f, h * 0.65f)
        lineTo(w * 0.36f, h * 0.70f)
        lineTo(w * 0.55f, h * 0.63f)
        lineTo(w * 0.76f, h * 0.68f)
        lineTo(w, h * 0.62f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(ridgePath, color = palette.ground.copy(alpha = 0.88f))
    drawSeaShimmer(palette, phase)
}

private fun DrawScope.drawLightRays(palette: ScenePalette, phase: Float, breathe: Float, alpha: Float) {
    val origin = Offset(size.width * 0.5f, size.height * -0.05f)
    for (i in 0 until 5) {
        val angleDeg = -32f + i * 16f + sin(phase * 2 * PI + i).toFloat() * 3.5f
        val rad = angleDeg * (PI / 180.0)
        val spread = 0.10f * breathe
        val len = size.height * 1.15f
        val p1 = Offset(origin.x + sin(rad - spread).toFloat() * len, origin.y + cos(rad - spread).toFloat() * len)
        val p2 = Offset(origin.x + sin(rad + spread).toFloat() * len, origin.y + cos(rad + spread).toFloat() * len)
        val rayPath = Path().apply {
            moveTo(origin.x, origin.y)
            lineTo(p1.x, p1.y)
            lineTo(p2.x, p2.y)
            close()
        }
        drawPath(
            path = rayPath,
            brush = Brush.verticalGradient(
                colors = listOf(palette.accent.copy(alpha = alpha), Color.Transparent)
            )
        )
    }
}

private fun DrawScope.drawFloatingMotes(
    palette: ScenePalette,
    motes: List<Triple<Float, Float, Float>>,
    phase: Float
) {
    val w = size.width
    val h = size.height
    motes.forEachIndexed { i, (bx, by, r) ->
        val yProgress = (by - phase * (0.30f + (i % 3) * 0.12f) + 2f) % 1f
        val xDrift = sin((phase * 2 * PI + i * 1.4)).toFloat() * 16f
        val alpha = sin(yProgress * PI).toFloat().coerceIn(0f, 1f) * 0.60f
        drawCircle(
            color = palette.accent.copy(alpha = alpha),
            radius = r,
            center = Offset(bx * w + xDrift, yProgress * h)
        )
    }
}

private fun DrawScope.drawLampstandMotif(center: Offset, radius: Float, gold: Color, breathe: Float) {
    val base = Offset(center.x, center.y + radius * 0.7f)
    drawLine(gold.copy(alpha = 0.75f), Offset(center.x, center.y - radius * 0.4f), base, strokeWidth = 4f)
    drawLine(gold.copy(alpha = 0.75f), Offset(center.x - radius * 0.35f, base.y), Offset(center.x + radius * 0.35f, base.y), strokeWidth = 5f)
    for (i in -3..3) {
        val fx = center.x + i * (radius * 0.25f)
        val fy = center.y - radius * (0.35f + (3 - abs(i)) * 0.04f)
        if (i != 0) {
            val arcPath = Path().apply {
                moveTo(center.x, center.y + radius * 0.25f)
                quadraticTo(center.x + i * radius * 0.2f, center.y + radius * 0.15f, fx, fy + 18f)
            }
            drawPath(arcPath, gold.copy(alpha = 0.55f), style = Stroke(width = 3f))
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.9f), gold.copy(alpha = 0.4f), Color.Transparent)),
            radius = 18f * breathe,
            center = Offset(fx, fy)
        )
        drawCircle(gold, radius = 5.5f, center = Offset(fx, fy))
    }
}

private fun DrawScope.drawScrollAndSealsMotif(center: Offset, r: Float, gold: Color, silver: Color, phase: Float) {
    drawRect(
        color = gold.copy(alpha = 0.18f),
        topLeft = Offset(center.x - r * 0.9f, center.y - r * 0.45f),
        size = Size(r * 1.8f, r * 0.9f)
    )
    drawRect(
        color = gold.copy(alpha = 0.7f),
        topLeft = Offset(center.x - r * 0.9f, center.y - r * 0.45f),
        size = Size(r * 1.8f, r * 0.9f),
        style = Stroke(width = 2.5f)
    )
    for (i in 0 until 7) {
        val angle = (i.toFloat() / 7f + phase * 0.1f) * 2f * PI.toFloat()
        val p = Offset(center.x + cos(angle) * r * 1.25f, center.y + sin(angle) * r * 1.0f)
        drawCircle(gold.copy(alpha = 0.35f), radius = 14f, center = p)
        drawCircle(silver, radius = 5f, center = p)
    }
}

private fun DrawScope.drawCelestialCrownMotif(center: Offset, r: Float, gold: Color, silver: Color, phase: Float) {
    drawCircle(
        brush = Brush.radialGradient(listOf(gold.copy(alpha = 0.6f), Color.Transparent)),
        radius = r * 0.75f,
        center = center
    )
    drawCircle(gold.copy(alpha = 0.55f), radius = r * 0.95f, center = center, style = Stroke(width = 2f))
    for (i in 0 until 12) {
        val angle = (i.toFloat() / 12f + phase * 0.08f) * 2f * PI.toFloat()
        val sx = center.x + cos(angle) * r * 1.15f
        val sy = center.y + sin(angle) * r * 1.15f
        drawCircle(silver, radius = 4.8f, center = Offset(sx, sy))
        drawCircle(gold.copy(alpha = 0.35f), radius = 12f, center = Offset(sx, sy))
    }
}

private fun DrawScope.drawOpenDoorwayMotif(center: Offset, halfW: Float, halfH: Float, gold: Color, breathe: Float) {
    val archPath = Path().apply {
        moveTo(center.x - halfW, center.y + halfH * 0.7f)
        lineTo(center.x - halfW, center.y - halfH * 0.2f)
        quadraticTo(center.x, center.y - halfH * 1.05f, center.x + halfW, center.y - halfH * 0.2f)
        lineTo(center.x + halfW, center.y + halfH * 0.7f)
        close()
    }
    drawPath(
        path = archPath,
        brush = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.75f * breathe.coerceAtMost(1f)), gold.copy(alpha = 0.42f), Color.Transparent))
    )
    drawPath(archPath, color = gold.copy(alpha = 0.85f), style = Stroke(width = 3.5f))
}

private fun DrawScope.drawSacredHaloMotif(center: Offset, r: Float, gold: Color, silver: Color, phase: Float) {
    drawCircle(gold.copy(alpha = 0.42f), radius = r * 0.85f, center = center, style = Stroke(width = 2.5f))
    drawCircle(silver.copy(alpha = 0.28f), radius = r * 1.15f, center = center, style = Stroke(width = 1.5f))
    val angle = phase * 2f * PI.toFloat()
    drawCircle(gold, radius = 5f, center = Offset(center.x + cos(angle) * r * 0.85f, center.y + sin(angle) * r * 0.85f))
}

private fun DrawScope.drawManuscriptBorder(gold: Color) {
    val pad = 18f
    drawRect(
        color = gold,
        topLeft = Offset(pad, pad),
        size = Size(size.width - pad * 2f, size.height - pad * 2f),
        style = Stroke(width = 2f)
    )
    drawRect(
        color = gold.copy(alpha = 0.22f),
        topLeft = Offset(pad + 8f, pad + 8f),
        size = Size(size.width - (pad + 8f) * 2f, size.height - (pad + 8f) * 2f),
        style = Stroke(width = 1f)
    )
}
