package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.DetourEntity
import com.example.data.db.SceneEntity
import com.example.ui.PatmosViewModel
import com.example.ui.theme.LivingTurquoise
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.MidnightVoid
import kotlin.math.roundToInt

/**
 * Illustrated Pilgrimage Map (NOT a flowchart): winding golden path rising from
 * the Isle of Patmos to the radiant summit of New Jerusalem, with luminous detour
 * branches to the Old Testament & Gospel prophetic visions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: PatmosViewModel,
    onOpenScene: (Long) -> Unit,
    onOpenDetour: (Long) -> Unit
) {
    val scenes by viewModel.activeScenes.collectAsStateWithLifecycle()
    val detours by viewModel.detours.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val meta by viewModel.journeyMeta.collectAsStateWithLifecycle()

    val completedIds = remember(progressList) { progressList.filter { it.isCompleted }.map { it.sceneId }.toSet() }
    val currentId = meta?.lastSceneId ?: scenes.firstOrNull()?.id

    var selectedScene by remember { mutableStateOf<SceneEntity?>(null) }
    var selectedDetour by remember { mutableStateOf<DetourEntity?>(null) }

    val scrollState = rememberScrollState()
    val rowHeightDp = 96.dp
    val topPaddingDp = 84.dp
    val totalHeightDp = topPaddingDp + rowHeightDp * scenes.size.coerceAtLeast(1) + 120.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A2844), Color(0xFF0E1D34), MidnightDeep, MidnightVoid)
                )
            )
    ) {
        // Header + Legend
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = "PILGRIMAGE MAP",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.6.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "From Patmos below toward the New Jerusalem summit • Tap any node to enter",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                MapLegendDot(Color(0xFF5FC7A6), "Completed")
                MapLegendDot(MaterialTheme.colorScheme.primary, "Current")
                MapLegendDot(MaterialTheme.colorScheme.outline, "Upcoming")
                MapLegendDot(LivingTurquoise, "Prophet Detour")
            }
        }

        // Scrollable illustrated map canvas — reverse order visually so New Jerusalem crowns the summit!
        Box(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState)) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(totalHeightDp)
            ) {
                val density = LocalDensity.current
                val widthPx = with(density) { maxWidth.toPx() }
                val rowHeightPx = with(density) { rowHeightDp.toPx() }
                val topPadPx = with(density) { topPaddingDp.toPx() }

                // Ordered from bottom (Patmos) to top (New Jerusalem)
                val nodePositions = remember(scenes, widthPx, rowHeightPx) {
                    scenes.mapIndexed { idx, s ->
                        val reverseIdx = scenes.lastIndex - idx
                        val xFrac = when {
                            idx == 0 || idx == scenes.lastIndex -> 0.50f
                            idx % 2 == 1 -> 0.30f
                            else -> 0.66f
                        }
                        val px = widthPx * xFrac
                        val py = topPadPx + reverseIdx * rowHeightPx + rowHeightPx * 0.5f
                        s.id to Offset(px, py)
                    }.toMap()
                }

                // Draw atmospheric summit glow, winding path, and detour branch lines
                val gold = MaterialTheme.colorScheme.primary
                val doneColor = Color(0xFF5FC7A6)
                val mutedPath = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Summit radiance behind New Jerusalem
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(gold.copy(alpha = 0.32f), LivingTurquoise.copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.5f, topPadPx * 0.9f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.5f, topPadPx * 0.9f)
                    )

                    // Subtle compass rings
                    drawCircle(
                        color = gold.copy(alpha = 0.08f),
                        radius = size.width * 0.35f,
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        style = Stroke(width = 1.5f)
                    )

                    // Winding golden pilgrimage road connecting consecutive nodes
                    for (i in 0 until scenes.lastIndex) {
                        val a = nodePositions[scenes[i].id] ?: continue
                        val b = nodePositions[scenes[i + 1].id] ?: continue
                        val path = Path().apply {
                            moveTo(a.x, a.y)
                            val midY = (a.y + b.y) / 2f
                            cubicTo(a.x, midY, b.x, midY, b.x, b.y)
                        }
                        val bothDone = scenes[i].id in completedIds && scenes[i + 1].id in completedIds
                        drawPath(
                            path = path,
                            color = if (bothDone) doneColor else if (scenes[i].id in completedIds) gold.copy(alpha = 0.8f) else mutedPath,
                            style = Stroke(
                                width = if (bothDone) 5f else 3.5f,
                                cap = StrokeCap.Round,
                                pathEffect = if (bothDone) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        )
                    }

                    // Draw dotted turquoise branches for prophet detours
                    scenes.forEachIndexed { idx, s ->
                        val base = nodePositions[s.id] ?: return@forEachIndexed
                        val sDetours = detours.filter { it.returnSceneId == s.id }
                        sDetours.take(1).forEach { _ ->
                            val branchX = if (base.x < size.width * 0.5f) size.width * 0.12f else size.width * 0.88f
                            val branchEnd = Offset(branchX, base.y)
                            drawLine(
                                color = LivingTurquoise.copy(alpha = 0.7f),
                                start = base,
                                end = branchEnd,
                                strokeWidth = 2.5f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                            )
                        }
                    }
                }

                // Summit New Jerusalem badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text("NEW JERUSALEM SUMMIT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }

                // Place tappable scene nodes & detour branch chips
                scenes.forEachIndexed { idx, s ->
                    val pos = nodePositions[s.id] ?: return@forEachIndexed
                    val isDone = s.id in completedIds
                    val isCurrent = s.id == currentId
                    val sDetours = detours.filter { it.returnSceneId == s.id }

                    // Scene node
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((pos.x - with(density) { 26.dp.toPx() }).roundToInt(), (pos.y - with(density) { 26.dp.toPx() }).roundToInt()) }
                            .clickable { selectedScene = s }
                            .testTag("map_node_${idx + 1}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .background(
                                        when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            isDone -> Color(0xFF1E4A40)
                                            else -> MaterialTheme.colorScheme.surface
                                        },
                                        CircleShape
                                    )
                                    .border(
                                        width = if (isCurrent) 2.5.dp else 1.5.dp,
                                        color = when {
                                            isCurrent -> Color.White
                                            isDone -> Color(0xFF5FC7A6)
                                            else -> MaterialTheme.colorScheme.outline
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(Icons.Filled.Check, "Completed", tint = Color(0xFF9AF0D4), modifier = Modifier.size(22.dp))
                                } else if (isCurrent) {
                                    Icon(Icons.Filled.LocationOn, "Current scene", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                                } else {
                                    Text("${idx + 1}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = s.mapLabel.ifBlank { s.stageLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) MaterialTheme.colorScheme.primary else Color.White,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    // Prophet detour branch button
                    sDetours.firstOrNull()?.let { d ->
                        val isLeft = pos.x < widthPx * 0.5f
                        val branchX = if (isLeft) with(density) { 8.dp.toPx() } else widthPx - with(density) { 92.dp.toPx() }
                        Surface(
                            onClick = { selectedDetour = d },
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LivingTurquoise.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .offset { IntOffset(branchX.roundToInt(), (pos.y - with(density) { 18.dp.toPx() }).roundToInt()) }
                                .width(86.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.DoorFront, null, tint = LivingTurquoise, modifier = Modifier.size(14.dp))
                                Text(
                                    text = d.prophetName.take(10),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Scene node detail sheet
    selectedScene?.let { s ->
        val sDetours = detours.filter { it.returnSceneId == s.id }
        ModalBottomSheet(onDismissRequest = { selectedScene = null }) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(s.referenceLabel().uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(s.title, style = MaterialTheme.typography.headlineSmall)
                Text(s.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (s.symbolList().isNotEmpty()) {
                    Text("Symbols: ${s.symbolList().joinToString(" • ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Button(
                    onClick = {
                        selectedScene = null
                        onOpenScene(s.id)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("map_enter_scene_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Enter Vision")
                }
                sDetours.forEach { d ->
                    OutlinedButton(
                        onClick = {
                            selectedScene = null
                            onOpenDetour(d.id)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.DoorFront, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Detour: ${d.prophetName} (${d.referenceLabel()})")
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Detour node detail sheet
    selectedDetour?.let { d ->
        ModalBottomSheet(onDismissRequest = { selectedDetour = null }) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("PROPHETIC DETOUR • ${d.portalType.uppercase()}", style = MaterialTheme.typography.labelSmall, color = LivingTurquoise)
                Text(d.title, style = MaterialTheme.typography.headlineSmall)
                Text(d.referenceLabel(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(d.connectionExplanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = {
                        selectedDetour = null
                        onOpenDetour(d.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.DoorFront, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Enter ${d.prophetName}'s Vision")
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(9.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
