package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.BibleVerseEntity
import com.example.data.db.DetourEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.SceneEntity
import com.example.data.model.AppMode
import com.example.data.model.ContentLabel
import com.example.ui.PatmosViewModel
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.CompactTtsBar
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.ProceduralSceneVisual
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneScreen(
    sceneId: Long,
    viewModel: PatmosViewModel,
    onBack: () -> Unit,
    onOpenScene: (Long) -> Unit,
    onOpenDetour: (Long) -> Unit,
    onOpenMap: () -> Unit
) {
    BackHandler { onBack() }

    val scenes by viewModel.activeScenes.collectAsStateWithLifecycle()
    val allHotspots by viewModel.allHotspots.collectAsStateWithLifecycle()
    val allDetours by viewModel.detours.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val returnSnap by viewModel.returnSnapshot.collectAsStateWithLifecycle()

    val sceneIndex = scenes.indexOfFirst { it.id == sceneId }.coerceAtLeast(0)
    val scene = scenes.getOrNull(sceneIndex) ?: return
    val prevScene = scenes.getOrNull(sceneIndex - 1)
    val nextScene = scenes.getOrNull(sceneIndex + 1)

    val sceneHotspots = remember(allHotspots, scene.id) { allHotspots.filter { it.sceneId == scene.id } }
    val sceneDetours = remember(allDetours, scene.id) { allDetours.filter { it.returnSceneId == scene.id } }
    val sceneProgress = remember(progressList, scene.id) { progressList.firstOrNull { it.sceneId == scene.id } }
    val isBookmarked = remember(bookmarks, scene.id) {
        bookmarks.any { it.sceneId == scene.id && it.detourId == null }
    }
    val sceneNotes = remember(notes, scene.id) { notes.filter { it.sceneId == scene.id && it.detourId == null } }

    var verses by remember(scene.id) { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }
    var panelExpanded by rememberSaveable(scene.id) { mutableStateOf(prefs.activeMode == AppMode.READ) }
    var showTtsControls by remember { mutableStateOf(false) }
    var selectedHotspot by remember { mutableStateOf<HotspotEntity?>(null) }
    var showNotesSheet by remember { mutableStateOf(false) }
    var showAccessSheet by remember { mutableStateOf(false) }
    var noteDraft by remember { mutableStateOf("") }
    var watchPaused by remember { mutableStateOf(false) }
    var watchSecondsElapsed by remember(scene.id) { mutableIntStateOf(0) }

    val listState = rememberLazyListState()

    // Load exact KJV verses from Room
    LaunchedEffect(scene.id, scene.bookName, scene.startChapter, scene.startVerse, scene.endChapter, scene.endVerse) {
        verses = viewModel.loadVersesForScene(scene)
        viewModel.onEnterScene(scene.id)
        val restoreIdx = if (returnSnap?.sceneId == scene.id) returnSnap!!.scrollOffset else sceneProgress?.lastScrollOffset ?: 0
        if (restoreIdx > 0) {
            listState.scrollToItem(restoreIdx.coerceAtMost(verses.size))
        }
    }

    // Automatically adjust panel expansion when switching modes while preserving reading scroll
    LaunchedEffect(prefs.activeMode) {
        if (prefs.activeMode == AppMode.READ) {
            panelExpanded = true
        }
    }

    // Save scroll position on leave
    DisposableEffect(scene.id) {
        onDispose {
            viewModel.saveSceneScroll(scene.id, listState.firstVisibleItemIndex)
        }
    }

    // WATCH mode auto-narration & auto-advance
    LaunchedEffect(prefs.activeMode, scene.id, watchPaused, verses.size) {
        if (prefs.activeMode == AppMode.WATCH && !watchPaused && verses.isNotEmpty()) {
            val script = buildString {
                append(scene.title).append(". ")
                if (scene.narrationDraft.isNotBlank()) {
                    append(scene.narrationDraft).append(". ")
                }
                append(verses.take(8).joinToString(" ") { it.text })
            }
            viewModel.ttsManager.speak(script, "Watch: ${scene.referenceLabel()}")
            watchSecondsElapsed = 0
            val target = scene.durationSeconds.coerceIn(25, 180)
            while (watchSecondsElapsed < target) {
                delay(1000L)
                if (watchPaused) break
                watchSecondsElapsed++
            }
            if (!watchPaused && nextScene != null) {
                viewModel.markSceneCompleted(scene.id, true)
                onOpenScene(nextScene.id)
            }
        }
    }

    val journeyProgress = if (scenes.isNotEmpty()) (sceneIndex + 1).toFloat() / scenes.size.toFloat() else 0f

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 1. Full-screen living visual backdrop (Ken Burns + effect-specific ambient layer)
        ProceduralSceneVisual(
            paletteKey = scene.paletteKey,
            artworkKey = scene.artworkKey,
            symbols = scene.symbolList(),
            contentDescription = scene.altText.ifBlank { scene.accessibilityDescription },
            mode = prefs.activeMode,
            styleOverride = scene.visualStyleOverride,
            movementStyle = scene.movementStyle,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Interactive Hotspots positioned across the visual canvas (WALK & WATCH modes)
        if (prefs.activeMode != AppMode.READ && !panelExpanded) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(top = 112.dp, bottom = 180.dp)
            ) {
                val maxW = constraints.maxWidth
                val maxH = constraints.maxHeight
                sceneHotspots.forEach { hs ->
                    val px = (hs.xFraction.coerceIn(0.12f, 0.88f) * maxW).roundToInt()
                    val py = (hs.yFraction.coerceIn(0.1f, 0.86f) * maxH).roundToInt()
                    HotspotBeacon(
                        hotspot = hs,
                        onClick = { selectedHotspot = hs },
                        modifier = Modifier
                            .offset { IntOffset(px - 24, py - 24) }
                            .testTag("hotspot_${hs.id}")
                    )
                }
            }
        }

        // 3. Top chrome: Back, Breadcrumbs, Mode Switcher, Quick Actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        viewModel.ttsManager.stop()
                        onBack()
                    },
                    modifier = Modifier.testTag("scene_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back to Journey", tint = MaterialTheme.colorScheme.onBackground)
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SCENE ${sceneIndex + 1} OF ${scenes.size}  •  ${scene.referenceLabel().uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = scene.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (prefs.creatorModeEnabled && scene.isProceduralVisual) {
                        Spacer(Modifier.height(2.dp))
                        ContentTypeBadge(ContentLabel.PROCEDURAL_VISUAL)
                    }
                }

                Row {
                    IconButton(
                        onClick = {
                            viewModel.toggleBookmark(
                                sceneId = scene.id,
                                detourId = null,
                                refLabel = scene.referenceLabel(),
                                title = scene.title,
                                excerpt = scene.summary.take(90)
                            )
                        },
                        modifier = Modifier.testTag("scene_bookmark_button")
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            if (isBookmarked) "Remove bookmark" else "Bookmark scene",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                        )
                    }
                    IconButton(
                        onClick = { showNotesSheet = true },
                        modifier = Modifier.testTag("scene_notes_button")
                    ) {
                        Icon(Icons.Filled.EditNote, "Scene notes", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    IconButton(
                        onClick = { showAccessSheet = true },
                        modifier = Modifier.testTag("scene_accessibility_button")
                    ) {
                        Icon(Icons.Filled.AccessibilityNew, "Accessibility & text size", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            }

            // Mode switcher row: READ | WALK | WATCH
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppMode.entries.forEach { m ->
                    val active = prefs.activeMode == m
                    FilterChip(
                        selected = active,
                        onClick = {
                            viewModel.setMode(m)
                            if (m != AppMode.WATCH) watchPaused = false
                            if (m == AppMode.READ) panelExpanded = true
                        },
                        label = {
                            Text(
                                m.displayName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                            containerColor = Color.Black.copy(alpha = 0.45f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = Color.White.copy(alpha = 0.18f),
                            selectedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("mode_chip_${m.name.lowercase()}")
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onOpenMap,
                    modifier = Modifier.testTag("scene_map_button")
                ) {
                    Icon(Icons.Filled.Map, "Open Pilgrimage Map", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 4. WATCH Mode overlay banner
        AnimatedVisibility(
            visible = prefs.activeMode == AppMode.WATCH,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 112.dp, start = 16.dp, end = 16.dp)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { watchPaused = !watchPaused }) {
                        Icon(
                            if (watchPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            if (watchPaused) "Resume watch" else "Pause watch",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = {
                        watchSecondsElapsed = 0
                        viewModel.ttsManager.replay()
                    }) {
                        Icon(Icons.Filled.Replay, "Replay scene", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        Text("WATCH PRESENTATION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        LinearProgressIndicator(
                            progress = { (watchSecondsElapsed.toFloat() / scene.durationSeconds.coerceAtLeast(25)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(3.dp).padding(top = 3.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (nextScene != null) {
                        IconButton(onClick = { onOpenScene(nextScene.id) }) {
                            Icon(Icons.Filled.SkipNext, "Skip to next scene", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // 5. Lower Scene Sheet + Collapsible Scripture + Detour Gateways + Pilgrimage Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Optional inline TTS bar
            AnimatedVisibility(visible = showTtsControls) {
                CompactTtsBar(
                    ttsState = ttsState,
                    showCaption = prefs.showCaptions,
                    onPlayPause = {
                        when {
                            ttsState.isSpeaking -> viewModel.ttsManager.pause()
                            ttsState.isPaused -> viewModel.ttsManager.resume()
                            else -> {
                                val narration = "${scene.title}. ${scene.narrationDraft} ${verses.joinToString(" ") { it.text }}"
                                viewModel.ttsManager.speak(narration, scene.referenceLabel())
                            }
                        }
                    },
                    onReplay = {
                        val narration = "${scene.title}. ${scene.narrationDraft} ${verses.joinToString(" ") { it.text }}"
                        viewModel.ttsManager.speak(narration, scene.referenceLabel())
                    },
                    onToggleMute = { viewModel.setMuted(!prefs.isMuted) },
                    onSpeedChange = { viewModel.setTtsSpeed(it) },
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Collapsible Scripture & Scene Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (panelExpanded) Modifier.fillMaxHeight(if (prefs.activeMode == AppMode.READ) 0.78f else 0.56f) else Modifier),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (panelExpanded) 0.94f else 0.80f),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    // Header row (tap to expand/collapse Scripture)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { panelExpanded = !panelExpanded }
                            .testTag("scripture_panel_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = scene.referenceLabel().uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = scene.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = if (panelExpanded) 2 else 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (sceneProgress?.isCompleted == true) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    "Completed",
                                    tint = Color(0xFF5FC7A6),
                                    modifier = Modifier.size(20.dp).padding(end = 2.dp)
                                )
                            }
                            Icon(
                                if (panelExpanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                if (panelExpanded) "Collapse Scripture panel" else "Expand Scripture panel",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    if (!panelExpanded) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = scene.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        // Quick detour gateway pills even when collapsed
                        if (sceneDetours.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            DetourGatewayRow(detours = sceneDetours) { d ->
                                viewModel.snapshotBeforeDetour(scene.id, listState.firstVisibleItemIndex, prefs.activeMode, d.id)
                                viewModel.ttsManager.stop()
                                onOpenDetour(d.id)
                            }
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            if (scene.contentWarning.isNotBlank()) {
                                item {
                                    Surface(
                                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = "Note: ${scene.contentWarning}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }

                            // Creator Narration block clearly labeled
                            if (scene.narrationDraft.isNotBlank()) {
                                item {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            ContentTypeBadge(ContentLabel.CREATOR_NARRATION)
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = scene.narrationDraft,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // Scripture section clearly labeled
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ContentTypeBadge(ContentLabel.SCRIPTURE)
                                    Text(
                                        text = "${scene.referenceLabel()} (${scene.translation})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (scene.isTransitionScene && scene.customTransitionText.isNotBlank()) {
                                item {
                                    Text(
                                        text = scene.customTransitionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            } else if (verses.isEmpty()) {
                                item {
                                    Text(
                                        text = "Loading exact KJV text from offline Room database…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(verses, key = { it.id }) { v ->
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = (12 * prefs.fontScale).sp
                                                )
                                            ) {
                                                append("${v.chapter}:${v.verse}  ")
                                            }
                                            append(v.text)
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            // Interactive symbol hotspots reachable even while Scripture is expanded
                            if (sceneHotspots.isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(4.dp))
                                    Text("TAP SYMBOLS IN THIS VISION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(4.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(sceneHotspots, key = { it.id }) { hsItem ->
                                            Surface(
                                                onClick = { selectedHotspot = hsItem },
                                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                                modifier = Modifier.testTag("hotspot_chip_${hsItem.id}")
                                            ) {
                                                Text(
                                                    hsItem.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (scene.symbolList().isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(4.dp))
                                    Text("SYMBOLS IN THIS VISION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(4.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(scene.symbolList()) { sym ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Text(
                                                    sym,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Prophetic Detour Gateways
                            if (sceneDetours.isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(6.dp))
                                    Text("PROPHETIC DETOUR GATEWAYS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(Modifier.height(6.dp))
                                    DetourGatewayRow(detours = sceneDetours) { d ->
                                        viewModel.snapshotBeforeDetour(scene.id, listState.firstVisibleItemIndex, prefs.activeMode, d.id)
                                        viewModel.ttsManager.stop()
                                        onOpenDetour(d.id)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Pilgrimage progress line
            LinearProgressIndicator(
                progress = { journeyProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.White.copy(alpha = 0.2f)
            )
            Spacer(Modifier.height(8.dp))

            // Bottom pilgrimage action bar: Previous | TTS | Walk Forward
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.ttsManager.stop()
                        if (prevScene != null) onOpenScene(prevScene.id) else onBack()
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.testTag("scene_previous_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (prevScene != null) "Prev" else "Home")
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.size(48.dp).testTag("scene_tts_toggle")
                ) {
                    IconButton(onClick = { showTtsControls = !showTtsControls }) {
                        Icon(
                            if (ttsState.isSpeaking) Icons.Filled.Pause else Icons.AutoMirrored.Filled.MenuBook,
                            "Toggle voice narration controls",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.markSceneCompleted(scene.id, true)
                        viewModel.ttsManager.stop()
                        if (nextScene != null) onOpenScene(nextScene.id) else onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.weight(1f).testTag("scene_walk_forward_button")
                ) {
                    Text(
                        if (nextScene != null) "Walk Forward" else "Complete Pilgrimage",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }

    // Hotspot info sheet
    selectedHotspot?.let { hs ->
        ModalBottomSheet(onDismissRequest = { selectedHotspot = null }) {
            Column(modifier = Modifier.padding(20.dp)) {
                ContentTypeBadge(
                    when (hs.contentLabel) {
                        "Scripture" -> ContentLabel.SCRIPTURE
                        "Interpretation" -> ContentLabel.INTERPRETATION
                        "Auto Suggestion" -> ContentLabel.AUTO_SUGGESTION
                        else -> ContentLabel.COMMENTARY
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text(hs.label, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                Text(hs.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                val detour = hs.linkedDetourId?.let { id -> sceneDetours.firstOrNull { it.id == id } }
                    ?: if (hs.targetType == "DETOUR") sceneDetours.firstOrNull() else null
                if (detour != null) {
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = {
                            selectedHotspot = null
                            viewModel.snapshotBeforeDetour(scene.id, listState.firstVisibleItemIndex, prefs.activeMode, detour.id)
                            viewModel.ttsManager.stop()
                            onOpenDetour(detour.id)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("hotspot_enter_detour_button")
                    ) {
                        Icon(Icons.Filled.DoorFront, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Enter ${detour.prophetName}'s Vision")
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Personal Notes sheet
    if (showNotesSheet) {
        ModalBottomSheet(onDismissRequest = { showNotesSheet = false }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContentTypeBadge(ContentLabel.USER_NOTES)
                    Text(scene.referenceLabel(), style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Add a personal reflection…") },
                    modifier = Modifier.fillMaxWidth().testTag("scene_note_input"),
                    minLines = 3
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (noteDraft.isNotBlank()) {
                            viewModel.addNote(scene.id, null, scene.referenceLabel(), noteDraft)
                            noteDraft = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("scene_save_note_button")
                ) {
                    Text("Save Note Offline")
                }
                if (sceneNotes.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    Text("Saved Notes (${sceneNotes.size})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    sceneNotes.take(4).forEach { n ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Text(n.body, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    // Accessibility quick sheet
    if (showAccessSheet) {
        ModalBottomSheet(onDismissRequest = { showAccessSheet = false }) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Reading & Accessibility", style = MaterialTheme.typography.headlineSmall)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Text Size (${(prefs.fontScale * 100).toInt()}%)", modifier = Modifier.weight(1f))
                }
                Slider(
                    value = prefs.fontScale,
                    onValueChange = { viewModel.setFontScale(it) },
                    valueRange = 0.85f..1.45f
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("High Contrast", modifier = Modifier.weight(1f))
                    Switch(checked = prefs.highContrast, onCheckedChange = { viewModel.setHighContrast(it) })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Animations", modifier = Modifier.weight(1f))
                    Switch(checked = prefs.animationsEnabled, onCheckedChange = { viewModel.setAnimationsEnabled(it) })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Reduce Motion", modifier = Modifier.weight(1f))
                    Switch(checked = prefs.reduceMotion, onCheckedChange = { viewModel.setReduceMotion(it) })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ambient Visuals", modifier = Modifier.weight(1f))
                    Switch(checked = prefs.ambientVisualsEnabled, onCheckedChange = { viewModel.setAmbientVisuals(it) })
                }
                if (scene.accessibilityDescription.isNotBlank()) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Scene Alt Description", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(scene.accessibilityDescription, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HotspotBeacon(
    hotspot: HotspotEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon: ImageVector = when {
        hotspot.targetType == "DETOUR" -> Icons.Filled.DoorFront
        hotspot.symbolName.contains("river") -> Icons.Filled.WaterDrop
        hotspot.symbolName.contains("lamp") -> Icons.Filled.WbTwilight
        hotspot.symbolName.contains("scroll") -> Icons.AutoMirrored.Filled.MenuBook
        else -> Icons.Filled.Star
    }
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                .border(
                    width = 1.6.dp,
                    color = if (hotspot.targetType == "DETOUR") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = "Hotspot: ${hotspot.label}",
                tint = if (hotspot.targetType == "DETOUR") MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Surface(
            color = Color.Black.copy(alpha = 0.68f),
            shape = RoundedCornerShape(6.dp)
        ) {
            Text(
                text = hotspot.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun DetourGatewayRow(
    detours: List<DetourEntity>,
    onOpenDetour: (DetourEntity) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(detours, key = { it.id }) { detour ->
            Surface(
                onClick = { onOpenDetour(detour) },
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                modifier = Modifier.testTag("detour_gateway_${detour.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.DoorFront,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = detour.portalType.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "${detour.prophetName} • ${detour.referenceLabel()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
