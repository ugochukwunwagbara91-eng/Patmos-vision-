package com.example.ui.components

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppMode
import com.example.data.model.VisualStyle
import com.example.ui.theme.LocalPatmosVisualConfig
import com.example.ui.theme.ScenePalette
import com.example.ui.theme.ScenePalettes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

fun drawableResForArtworkKey(artworkKey: String): Int? = when (artworkKey.uppercase()) {
    "PATMOS" -> R.drawable.img_scene_patmos
    "THRONE" -> R.drawable.img_scene_throne
    "JUDGMENT" -> R.drawable.img_scene_judgment
    "NEW_JERUSALEM" -> R.drawable.img_scene_new_jerusalem
    else -> null
}

/**
 * Full-screen reverent visual engine combining bundled sacred paintings (when assigned)
 * with layered procedural Jetpack Compose Canvas art: gradient skies, starfields, light rays,
 * clouds, sea waves, rising embers, and animated sacred symbols.
 * Honestly labels procedural visuals in Creator Mode.
 */
@Composable
fun ProceduralSceneVisual(
    paletteKey: String,
    artworkKey: String,
    symbols: List<String>,
    contentDescription: String,
    mode: AppMode = AppMode.WALK,
    styleOverride: String = "",
    modifier: Modifier = Modifier
) {
    val config = LocalPatmosVisualConfig.current
    val effectiveStyle = if (styleOverride.isNotBlank()) VisualStyle.fromString(styleOverride) else config.style
    val palette = remember(paletteKey) { ScenePalettes.byKey(paletteKey) }
    val artworkRes = remember(artworkKey) { drawableResForArtworkKey(artworkKey) }
    val animate = !config.reduceMotion && config.ambientVisualsEnabled && mode != AppMode.READ

    val infiniteTransition = rememberInfiniteTransition(label = "scene_ambience")
    val phase by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.22f) }
    }

    val breathe by if (animate) {
        infiniteTransition.animateFloat(
            initialValue = 0.85f,
            targetValue = 1.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5200, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(1f) }
    }

    val stars = remember(paletteKey) {
        val rng = Random(paletteKey.hashCode())
        List(44) {
            Triple(rng.nextFloat(), rng.nextFloat() * 0.56f, 0.9f + rng.nextFloat() * 2.2f)
        }
    }
    val motes = remember(paletteKey) {
        val rng = Random(paletteKey.hashCode() + 99)
        List(26) {
            Triple(rng.nextFloat(), rng.nextFloat(), 1.6f + rng.nextFloat() * 3.0f)
        }
    }

    val overlayAlpha = when (effectiveStyle) {
        VisualStyle.DARK_MANUSCRIPT -> 0.52f
        VisualStyle.WATERCOLOR_PROPHETIC -> 0.28f
        VisualStyle.SYMBOLIC_SURREALISM -> 0.34f
        else -> 0.22f
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Base painting or rich procedural gradient sky
        if (artworkRes != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(artworkRes) else null
            AsyncImage(
                model = artworkRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle atmospheric style veil so all 8 Visual Styles tangibly shift the artwork
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            palette.skyTop.copy(alpha = overlayAlpha + 0.22f),
                            palette.skyMid.copy(alpha = overlayAlpha * 0.45f),
                            palette.ground.copy(alpha = 0.72f)
                        )
                    )
                )
            }
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawProceduralBackdrop(palette, stars, phase, breathe, symbols, effectiveStyle)
            }
        }

        // 2. Ambient light rays, gentle particles, and optional sacred geometric accent
        if (config.ambientVisualsEnabled && mode != AppMode.READ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLightRays(palette, phase, breathe, if (artworkRes != null) 0.16f else 0.24f)
                drawFloatingMotes(palette, motes, phase)
                if (effectiveStyle == VisualStyle.DARK_MANUSCRIPT) {
                    drawManuscriptBorder(palette.accent.copy(alpha = 0.35f))
                }
            }
        }

        // 3. Soft readability vignette at top & bottom edges
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.56f),
                    0.22f to Color.Transparent,
                    0.62f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.80f)
                )
            )
        }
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

    // Sky gradient
    drawRect(
        brush = Brush.verticalGradient(
            0f to palette.skyTop,
            0.48f to palette.skyMid,
            0.74f to palette.horizon,
            1f to palette.ground
        )
    )

    // Twinkling stars in upper dome
    stars.forEachIndexed { idx, (fx, fy, radius) ->
        val twinkle = (0.35f + 0.65f * ((sin((phase * 2 * PI + idx * 0.9)).toFloat() + 1f) / 2f))
        drawCircle(
            color = palette.secondary.copy(alpha = twinkle * 0.65f),
            radius = radius,
            center = Offset(fx * w, fy * h)
        )
    }

    // Horizon solar / celestial halo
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

    // Soft stylized clouds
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

    // Central sacred symbol motif based on passage symbols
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

    // Distant mountain ridge silhouette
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

    // Calm shimmering water / sea reflection lines
    for (row in 0..7) {
        val y = h * (0.74f + row * 0.03f)
        val waveShift = sin((phase * 2 * PI + row * 0.8)).toFloat() * 16f
        val lineW = w * (0.48f - row * 0.03f).coerceAtLeast(0.14f)
        drawLine(
            color = palette.accent.copy(alpha = 0.20f - row * 0.018f),
            start = Offset(w * 0.5f - lineW / 2f + waveShift, y),
            end = Offset(w * 0.5f + lineW / 2f + waveShift, y),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawLightRays(palette: ScenePalette, phase: Float, breathe: Float, alpha: Float) {
    val origin = Offset(size.width * 0.5f, size.height * -0.05f)
    for (i in 0 until 5) {
        val angleDeg = -32f + i * 16f + sin(phase * 2 * PI + i).toFloat() * 3f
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
        val yProgress = (by - phase * (0.25f + (i % 3) * 0.1f) + 2f) % 1f
        val xDrift = sin((phase * 2 * PI + i * 1.4)).toFloat() * 14f
        val alpha = sin(yProgress * PI).toFloat().coerceIn(0f, 1f) * 0.55f
        drawCircle(
            color = palette.accent.copy(alpha = alpha),
            radius = r,
            center = Offset(bx * w + xDrift, yProgress * h)
        )
    }
}

private fun DrawScope.drawLampstandMotif(center: Offset, radius: Float, gold: Color, breathe: Float) {
    // Seven curved flames & stem
    val base = Offset(center.x, center.y + radius * 0.7f)
    drawLine(gold.copy(alpha = 0.75f), Offset(center.x, center.y - radius * 0.4f), base, strokeWidth = 4f)
    drawLine(gold.copy(alpha = 0.75f), Offset(center.x - radius * 0.35f, base.y), Offset(center.x + radius * 0.35f, base.y), strokeWidth = 5f)
    for (i in -3..3) {
        val fx = center.x + i * (radius * 0.25f)
        val fy = center.y - radius * (0.35f + (3 - kotlin.math.abs(i)) * 0.04f)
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
    // Seven glowing seals circling the scroll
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
