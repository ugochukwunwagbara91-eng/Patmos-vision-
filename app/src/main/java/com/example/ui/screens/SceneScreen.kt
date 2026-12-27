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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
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
import com.example.data.seed.ProphetPortal
import com.example.data.seed.ProphetPortalsData
import com.example.ui.PatmosViewModel
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.CompactTtsBar
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.ProceduralSceneVisual
import com.example.ui.components.ProphecyPanelSheet
import com.example.ui.components.ProphetPortalCornerRow
import kotlinx.coroutines.delay
import kotlin.math.abs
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
    val scenePortals = remember(scene.orderIndex) { ProphetPortalsData.portalsForSceneNumber(scene.orderIndex + 1) }
    val sceneProgress = remember(progressList, scene.id) { progressList.firstOrNull { it.sceneId == scene.id } }
    val isBookmarked = remember(bookmarks, scene.id) {
        bookmarks.any { it.sceneId == scene.id && it.detourId == null }
    }
    val sceneNotes = remember(notes, scene.id) { notes.filter { it.sceneId == scene.id && it.detourId == null } }

    var verses by remember(scene.id) { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }
    var panelExpanded by rememberSaveable(scene.id) { mutableStateOf(prefs.activeMode == AppMode.READ) }
    var showTtsControls by remember { mutableStateOf(false) }
    var selectedHotspot by remember { mutableStateOf<HotspotEntity?>(null) }
    var selectedPortal by remember { mutableStateOf<ProphetPortal?>(null) }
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

        // 2. Interactive Hotspots positioned across the visual canvas with safe-margin label flipping
        if (prefs.activeMode != AppMode.READ && !panelExpanded) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(
                        top = if (scenePortals.isNotEmpty()) 164.dp else 128.dp,
                        bottom = 196.dp
                    )
            ) {
                val density = LocalDensity.current
                val maxW = constraints.maxWidth
                val maxH = constraints.maxHeight
                val marginPx = with(density) { 12.dp.roundToPx() }
                val beaconPx = with(density) { 44.dp.roundToPx() }
                val halfBeaconPx = beaconPx / 2
                val gapPx = with(density) { 6.dp.roundToPx() }
                val maxChipDp = 176.dp

                val placedPoints = remember(sceneHotspots, maxW, maxH) {
                    sceneHotspots.mapIndexed { idx, hs ->
                        val baseX = (hs.xFraction.coerceIn(0.14f, 0.86f) * maxW).roundToInt()
                            .coerceIn(marginPx + halfBeaconPx, (maxW - marginPx - halfBeaconPx).coerceAtLeast(marginPx + halfBeaconPx))
                        var baseY = (hs.yFraction.coerceIn(0.10f, 0.86f) * maxH).roundToInt()
                            .coerceIn(marginPx + halfBeaconPx, (maxH - marginPx - halfBeaconPx).coerceAtLeast(marginPx + halfBeaconPx))
                        // Subtle vertical stagger if two beacons sit nearly on top of each other
                        if (idx > 0) {
                            val prev = sceneHotspots[idx - 1]
                            if (abs(prev.xFraction - hs.xFraction) < 0.16f && abs(prev.yFraction - hs.yFraction) < 0.14f) {
                                baseY = (baseY + with(density) { 52.dp.roundToPx() })
                                    .coerceAtMost((maxH - marginPx - halfBeaconPx).coerceAtLeast(marginPx + halfBeaconPx))
                            }
                        }
                        Triple(hs, baseX, baseY)
                    }
                }

                placedPoints.forEach { (hs, cx, cy) ->
                    val labelOnLeft = hs.xFraction > 0.54f
                    val labelOnRight = hs.xFraction < 0.46f

                    // Beacon button centered strictly at (cx, cy)
                    HotspotBeaconCircle(
                        hotspot = hs,
                        onClick = { selectedHotspot = hs },
                        modifier = Modifier
                            .offset { IntOffset(cx - halfBeaconPx, cy - halfBeaconPx) }
                            .testTag("hotspot_${hs.id}")
                    )

                    // Label pill positioned strictly inside screen safe margins, flipped away from edge
                    when {
                        labelOnLeft -> {
                            val availPx = (cx - halfBeaconPx - gapPx - marginPx).coerceAtLeast(with(density) { 84.dp.roundToPx() })
                            val availDp: Dp = with(density) { availPx.toDp() }.coerceAtMost(maxChipDp)
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(marginPx, cy - halfBeaconPx) }
                                    .width(with(density) { (cx - halfBeaconPx - gapPx - marginPx).coerceAtLeast(1).toDp() })
                                    .height(44.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                HotspotLabelPill(
                                    label = hs.label,
                                    textAlign = TextAlign.End,
                                    onClick = { selectedHotspot = hs },
                                    modifier = Modifier.widthIn(max = availDp)
                                )
                            }
                        }
                        labelOnRight -> {
                            val startX = cx + halfBeaconPx + gapPx
                            val availPx = (maxW - marginPx - startX).coerceAtLeast(with(density) { 84.dp.roundToPx() })
                            val availDp: Dp = with(density) { availPx.toDp() }.coerceAtMost(maxChipDp)
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(startX, cy - halfBeaconPx) }
                                    .width(with(density) { (maxW - marginPx - startX).coerceAtLeast(1).toDp() })
                                    .height(44.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                HotspotLabelPill(
                                    label = hs.label,
                                    textAlign = TextAlign.Start,
                                    onClick = { selectedHotspot = hs },
                                    modifier = Modifier.widthIn(max = availDp)
                                )
                            }
                        }
                        else -> {
                            // Centered hotspot: place label directly below (or above if near bottom) clamped to safe margins
                            val showAbove = cy > maxH - with(density) { 78.dp.roundToPx() }
                            val labelY = if (showAbove) {
                                (cy - halfBeaconPx - with(density) { 38.dp.roundToPx() }).coerceAtLeast(0)
                            } else {
                                (cy + halfBeaconPx + gapPx).coerceAtMost((maxH - with(density) { 36.dp.roundToPx() }).coerceAtLeast(0))
                            }
                            val maxCenteredDp: Dp = with(density) { (maxW - marginPx * 2).coerceAtLeast(120).toDp() }.coerceAtMost(210.dp)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .offset { IntOffset(0, labelY) },
                                contentAlignment = Alignment.TopCenter
                            ) {
                                HotspotLabelPill(
                                    label = hs.label,
                                    textAlign = TextAlign.Center,
                                    onClick = { selectedHotspot = hs },
                                    modifier = Modifier.widthIn(max = maxCenteredDp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2b. Faded Antique-Gold Prophet Portals in upper corners (never covers subject, title, Scripture, or buttons)
        if (prefs.activeMode != AppMode.READ && !panelExpanded && scenePortals.isNotEmpty()) {
            ProphetPortalCornerRow(
                portals = scenePortals,
                visitedIds = prefs.visitedProphetPortals,
                onSelectPortal = { portal ->
                    viewModel.markProphetPortalVisited(portal.id)
                    selectedPortal = portal
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(
                        top = if (prefs.activeMode == AppMode.WATCH) 172.dp else 118.dp,
                        start = 10.dp,
                        end = 10.dp
                    )
            )
        }

        // 3. Top chrome: Back, full readable Scene X of 64 • Reference & Title, Bookmark, Notes, Mode Switcher
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp)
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
                    modifier = Modifier.weight(1f).padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scene ${sceneIndex + 1} of ${scenes.size} • ${scene.referenceLabel()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.25.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Text(
                        text = scene.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 14.5.sp,
                            lineHeight = 18.sp
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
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
                }
            }

            // Mode switcher row: READ | WALK | WATCH + Accessibility & Map
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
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
                    onClick = { showAccessSheet = true },
                    modifier = Modifier.testTag("scene_accessibility_button")
                ) {
                    Icon(Icons.Filled.AccessibilityNew, "Accessibility & text size", tint = MaterialTheme.colorScheme.onBackground)
                }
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

                            // Prophet Portals reachable in READ mode / expanded Scripture view too
                            if (scenePortals.isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(4.dp))
                                    Text("PROPHET PORTALS (OT CONNECTIONS)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(4.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(scenePortals, key = { it.id }) { portal ->
                                            val visited = portal.id in prefs.visitedProphetPortals
                                            Surface(
                                                onClick = {
                                                    viewModel.markProphetPortalVisited(portal.id)
                                                    selectedPortal = portal
                                                },
                                                color = Color(0xFF1A2233),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(0.8.dp, Color(0xFFD9B66C).copy(alpha = 0.55f)),
                                                modifier = Modifier.testTag("prophet_chip_${portal.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    if (visited) {
                                                        Icon(Icons.Filled.CheckCircle, "Visited", tint = Color(0xFF5FC7A6), modifier = Modifier.size(14.dp))
                                                    } else {
                                                        Icon(Icons.Filled.AutoAwesome, null, tint = Color(0xFFD9B66C), modifier = Modifier.size(14.dp))
                                                    }
                                                    Text(
                                                        "${portal.prophetName} • ${portal.connectionType.label}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFD9B66C)
                                                    )
                                                }
                                            }
                                        }
                                    }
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
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        hotspotIconFor(hsItem),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                    Text(
                                                        hsItem.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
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

    // Old Testament Prophet Portal Panel
    selectedPortal?.let { portal ->
        ProphecyPanelSheet(
            portal = portal,
            isVisited = portal.id in prefs.visitedProphetPortals,
            loadOtVerses = { b, c1, v1, c2, v2 -> viewModel.loadVersesForRange(b, c1, v1, c2, v2) },
            onReturnToScene = { selectedPortal = null }
        )
    }
}

/**
 * Matches every hotspot across all 64 scenes to an accurate symbol icon based on both
 * its label and symbolName (never overriding Star/Flame/Scroll with a generic Door icon).
 */
internal fun hotspotIconFor(hotspot: HotspotEntity): ImageVector {
    val label = hotspot.label.lowercase()
    val sym = hotspot.symbolName.lowercase()
    val combined = "$label $sym"

    return when {
        // Stars / Light / Celestial
        label.contains("star") || label.contains("morning star") || label.contains("light") || label.contains("hair white") || label.contains("spark") -> Icons.Filled.Star
        label.contains("sun") || label.contains("dawn") -> Icons.Filled.WbSunny
        label.contains("moon") || label.contains("eclipse") || label.contains("night") -> Icons.Filled.NightlightRound

        // Lampstands / Flames / Fire / Incense / Bowls / Altar
        label.contains("lamp") || label.contains("candlestick") || label.contains("flame") || label.contains("fire") ||
            label.contains("smoke") || label.contains("censer") || label.contains("incense") || label.contains("altar") ||
            label.contains("vial") || label.contains("bowl") || label.contains("cup") || label.contains("lantern") ||
            label.contains("hail") || label.contains("gold tried") -> Icons.Filled.LocalFireDepartment

        // Scrolls / Books / Gospel / Mystery / Word / Testimony
        label.contains("scroll") || label.contains("book") || label.contains("mystery") || label.contains("gospel") ||
            label.contains("word") || label.contains("prophecy") || label.contains("testimony") || label.contains("manna") ||
            label.contains("repented") || label.contains("righteous art") || label.contains("third part") ||
            label.contains("come and see") -> Icons.AutoMirrored.Filled.MenuBook

        // Keys / Chains
        label.contains("key") || label.contains("chain") -> Icons.Filled.VpnKey

        // Seals / Rings / Silence
        label.contains("seal") || label.contains("mark") || label.contains("silence") -> Icons.Filled.Verified

        // Balances / Scales
        label.contains("balance") || label.contains("scale") -> Icons.Filled.Balance

        // Trumpet / Voice
        label.contains("trumpet") || label.contains("voice") || label.contains("anthem") || label.contains("alleluia") || label.contains("hallelujah") -> Icons.Filled.Campaign

        // Swords / Spiritual armor / Michael
        label.contains("sword") || label.contains("michael") || label.contains("overcome") || label.contains("deception") -> Icons.Filled.Shield

        // Doors / Gates / Archways
        label.contains("door") || label.contains("gate") || label.contains("come out") || label.contains("stand") -> Icons.Filled.DoorFront

        // Temple / Sanctuary / Pillars / Ark / City
        label.contains("temple") || label.contains("ark") || label.contains("pillar") || label.contains("city") ||
            label.contains("measuring") || label.contains("statue") || label.contains("image") -> Icons.Filled.AccountBalance

        // Water / River / Sea / Springs / Ships / Millstone
        label.contains("river") || label.contains("water") || label.contains("sea") || label.contains("fountain") ||
            label.contains("spring") || label.contains("wormwood") || label.contains("euphrates") || label.contains("flood") ||
            label.contains("ship") || label.contains("millstone") || label.contains("winds") -> Icons.Filled.WaterDrop

        // Trees / Olive / Palm / Harvest / Wheat / Leaves
        label.contains("tree") || label.contains("olive") || label.contains("palm") || label.contains("wheat") ||
            label.contains("grain") || label.contains("harvest") || label.contains("wilderness") -> Icons.Filled.Park

        // Crowns / Thrones / King / Victory
        label.contains("crown") || label.contains("throne") || label.contains("king") || label.contains("lion") ||
            label.contains("elder") || label.contains("gemstone") -> Icons.Filled.WorkspacePremium

        // Clouds / Rainbow / Eagle / Wings
        label.contains("cloud") || label.contains("rainbow") || label.contains("eagle") || label.contains("wing") -> Icons.Filled.Cloud

        // Fallback by symbolName token
        sym.contains("river") -> Icons.Filled.WaterDrop
        sym.contains("lamp") -> Icons.Filled.LocalFireDepartment
        sym.contains("scroll") -> Icons.AutoMirrored.Filled.MenuBook
        sym.contains("tree") -> Icons.Filled.Park
        sym.contains("scale") -> Icons.Filled.Balance
        sym.contains("ring") -> Icons.Filled.Verified
        sym.contains("portal") -> Icons.Filled.DoorFront
        sym.contains("star") -> Icons.Filled.Star
        else -> Icons.Filled.AutoAwesome
    }
}

@Composable
private fun HotspotBeaconCircle(
    hotspot: HotspotEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = remember(hotspot.label, hotspot.symbolName) { hotspotIconFor(hotspot) }
    val isDetour = hotspot.targetType == "DETOUR"
    val ringColor = if (isDetour) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color.Black.copy(alpha = 0.62f), CircleShape)
                .border(width = if (isDetour) 2.dp else 1.5.dp, color = ringColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = "Hotspot: ${hotspot.label}",
                tint = ringColor,
                modifier = Modifier.size(20.dp)
            )
        }
        if (isDetour) {
            // Tiny portal dot indicator without replacing the symbol's real icon
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .size(10.dp)
                    .background(MaterialTheme.colorScheme.secondary, CircleShape)
                    .border(1.dp, Color.Black, CircleShape)
            )
        }
    }
}

@Composable
private fun HotspotLabelPill(
    label: String,
    textAlign: TextAlign,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick),
        contentAlignment = when (textAlign) {
            TextAlign.End -> Alignment.CenterEnd
            TextAlign.Start -> Alignment.CenterStart
            else -> Alignment.Center
        }
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.78f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.24f))
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color.White,
                textAlign = textAlign,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
