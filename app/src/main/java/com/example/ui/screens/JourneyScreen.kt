package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.SceneEntity
import com.example.data.model.ContentLabel
import com.example.ui.PatmosViewModel
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.artworkModelForKey
import com.example.ui.components.drawableResForArtworkKey
import com.example.ui.theme.ScenePalettes

@Composable
fun JourneyScreen(
    viewModel: PatmosViewModel,
    onOpenScene: (Long) -> Unit,
    onOpenMap: () -> Unit
) {
    val scenes by viewModel.activeScenes.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val detours by viewModel.detours.collectAsStateWithLifecycle()
    val meta by viewModel.journeyMeta.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    val completedIds = remember(progressList) { progressList.filter { it.isCompleted }.map { it.sceneId }.toSet() }
    val resumeScene = remember(scenes, meta) {
        scenes.firstOrNull { it.id == meta?.lastSceneId } ?: scenes.firstOrNull()
    }
    val completedCount = scenes.count { it.id in completedIds }
    val completionRatio = if (scenes.isNotEmpty()) completedCount.toFloat() / scenes.size.toFloat() else 0f
    val weekAgo = remember { System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000 }
    val completedThisWeek = progressList.count { it.isCompleted && (it.completedAt ?: 0L) >= weekAgo }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Cinematic Hero Banner
            item {
                val heroModel = resumeScene?.let { artworkModelForKey(it.artworkKey) } ?: R.drawable.img_scene_patmos
                val heroFallbackRes = resumeScene?.let { drawableResForArtworkKey(it.artworkKey) } ?: R.drawable.img_scene_patmos
                val previewPainter = if (LocalInspectionMode.current) painterResource(heroFallbackRes) else null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 14f)
                ) {
                    AsyncImage(
                        model = heroModel,
                        contentDescription = "Patmos Vision pilgrimage hero painting",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to Color.Black.copy(alpha = 0.55f),
                                    0.45f to Color.Black.copy(alpha = 0.30f),
                                    1f to MaterialTheme.colorScheme.background
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "PATMOS VISION",
                                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${prefs.globalVisualStyle.displayName} • Offline KJV",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            // Progress ring
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                                CircularProgressIndicator(
                                    progress = { completionRatio },
                                    modifier = Modifier.fillMaxSize(),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = Color.White.copy(alpha = 0.2f),
                                    strokeWidth = 4.dp
                                )
                                Text(
                                    text = "${(completionRatio * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }

                        Column {
                            if (resumeScene != null) {
                                Text(
                                    text = if (completedCount > 0) "CONTINUE PILGRIMAGE" else "BEGIN YOUR PILGRIMAGE",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = resumeScene.title,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${resumeScene.referenceLabel()} • ${resumeScene.atmosphere}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onOpenScene(resumeScene.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.testTag("journey_continue_button")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (completedCount > 0) stringResource(R.string.action_continue_journey)
                                            else stringResource(R.string.action_begin_journey)
                                        )
                                    }
                                    Surface(
                                        onClick = onOpenMap,
                                        color = Color.Black.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                                        modifier = Modifier.testTag("journey_open_map_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("View Map", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Stats Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    JourneyStatCard("Completed", "$completedCount / ${scenes.size}", Modifier.weight(1f))
                    JourneyStatCard("This Week", "$completedThisWeek scenes", Modifier.weight(1f))
                    JourneyStatCard("Detours", "${detours.size} visions", Modifier.weight(1f))
                }
            }

            // Tagline & Official Creator Order heading
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "THE PILGRIMAGE PATH",
                            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 1.sp),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Creator Order",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Ordered Scene Cards
            itemsIndexed(scenes, key = { _, s -> s.id }) { index, scene ->
                val isDone = scene.id in completedIds
                val isCurrent = scene.id == resumeScene?.id
                val sceneDetourCount = detours.count { it.returnSceneId == scene.id }
                JourneySceneCard(
                    order = index + 1,
                    scene = scene,
                    isCompleted = isDone,
                    isCurrent = isCurrent,
                    detourCount = sceneDetourCount,
                    showCreatorMeta = prefs.creatorModeEnabled,
                    onClick = { onOpenScene(scene.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun JourneyStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun JourneySceneCard(
    order: Int,
    scene: SceneEntity,
    isCompleted: Boolean,
    isCurrent: Boolean,
    detourCount: Int,
    showCreatorMeta: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ScenePalettes.byKey(scene.paletteKey)
    val artModel = remember(scene.artworkKey) { artworkModelForKey(scene.artworkKey) }
    val artRes = remember(scene.artworkKey) { drawableResForArtworkKey(scene.artworkKey) }
    val borderColor = when {
        isCurrent -> MaterialTheme.colorScheme.primary
        isCompleted -> Color(0xFF5FC7A6).copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("journey_scene_card_$order"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(if (isCurrent) 1.4.dp else 0.8.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thumbnail: bundled artwork or procedural palette tile
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(listOf(palette.skyTop, palette.skyMid, palette.horizon))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (artModel != null) {
                    val previewPainter = if (LocalInspectionMode.current && artRes != null) painterResource(artRes) else null
                    AsyncImage(
                        model = artModel,
                        contentDescription = scene.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = "Procedural visual scene",
                        tint = palette.accent,
                        modifier = Modifier.size(26.dp)
                    )
                }
                // Step badge overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp)
                        .background(Color.Black.copy(alpha = 0.7f), CircleShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "$order",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = scene.referenceLabel(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isCompleted) {
                        Icon(Icons.Filled.CheckCircle, "Completed", tint = Color(0xFF5FC7A6), modifier = Modifier.size(14.dp))
                    }
                    if (showCreatorMeta) {
                        StatusPill(scene.status)
                    }
                }
                Text(
                    text = scene.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = scene.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (detourCount > 0 || (showCreatorMeta && scene.isProceduralVisual)) {
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (detourCount > 0) {
                            Icon(Icons.Filled.DoorFront, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(13.dp))
                            Text(
                                text = "$detourCount prophet detour${if (detourCount > 1) "s" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        if (showCreatorMeta && scene.isProceduralVisual) {
                            ContentTypeBadge(ContentLabel.PROCEDURAL_VISUAL)
                        }
                    }
                }
            }

            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Enter scene",
                tint = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
