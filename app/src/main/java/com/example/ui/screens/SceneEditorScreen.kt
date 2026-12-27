package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.BibleVerseEntity
import com.example.data.db.CrossReferenceEntity
import com.example.data.db.HotspotEntity
import com.example.data.db.SceneEntity
import com.example.data.model.ContentLabel
import com.example.data.model.SceneArtworkKey
import com.example.data.model.SceneStatus
import com.example.data.model.VisualStyle
import com.example.engine.AutoScenePackage
import com.example.engine.ImpactApplyOption
import com.example.engine.ImpactReport
import com.example.ui.PatmosViewModel
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.StatusPill
import com.example.ui.theme.ScenePalettes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SceneEditorScreen(
    sceneId: Long,
    viewModel: PatmosViewModel,
    onBack: () -> Unit,
    onPreview: (Long) -> Unit
) {
    BackHandler { onBack() }
    val scope = rememberCoroutineScope()

    val scenes by viewModel.scenes.collectAsStateWithLifecycle()
    val books by viewModel.books.collectAsStateWithLifecycle()
    val hotspotsFlow by remember(sceneId) { viewModel.repository.observeHotspots(sceneId) }.collectAsStateWithLifecycle(emptyList())
    val detoursFlow by remember(sceneId) { viewModel.repository.observeDetoursForScene(sceneId) }.collectAsStateWithLifecycle(emptyList())
    val versions by remember(sceneId) { viewModel.repository.observeVersions(sceneId) }.collectAsStateWithLifecycle(emptyList())
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    val original = scenes.firstOrNull { it.id == sceneId } ?: return

    // Editable fields
    var title by remember(original.id, original.versionNumber) { mutableStateOf(original.title) }
    var bookName by remember(original.id, original.versionNumber) { mutableStateOf(original.bookName) }
    var startChapter by remember(original.id, original.versionNumber) { mutableStateOf(original.startChapter.toString()) }
    var startVerse by remember(original.id, original.versionNumber) { mutableStateOf(original.startVerse.toString()) }
    var endChapter by remember(original.id, original.versionNumber) { mutableStateOf(original.endChapter.toString()) }
    var endVerse by remember(original.id, original.versionNumber) { mutableStateOf(original.endVerse.toString()) }
    var summary by remember(original.id, original.versionNumber) { mutableStateOf(original.summary) }
    var creatorInstruction by remember(original.id, original.versionNumber) { mutableStateOf(original.creatorInstruction) }
    var atmosphere by remember(original.id, original.versionNumber) { mutableStateOf(original.atmosphere) }
    var mainLocation by remember(original.id, original.versionNumber) { mutableStateOf(original.mainLocation) }
    var characters by remember(original.id, original.versionNumber) { mutableStateOf(original.characters) }
    var symbols by remember(original.id, original.versionNumber) { mutableStateOf(original.symbols) }
    var paletteKey by remember(original.id, original.versionNumber) { mutableStateOf(original.paletteKey) }
    var artworkKey by remember(original.id, original.versionNumber) { mutableStateOf(original.artworkKey) }
    var visualStyleOverride by remember(original.id, original.versionNumber) { mutableStateOf(original.visualStyleOverride) }
    var cameraDirection by remember(original.id, original.versionNumber) { mutableStateOf(original.cameraDirection) }
    var movementStyle by remember(original.id, original.versionNumber) { mutableStateOf(original.movementStyle) }
    var narrationDraft by remember(original.id, original.versionNumber) { mutableStateOf(original.narrationDraft) }
    var durationSeconds by remember(original.id, original.versionNumber) { mutableStateOf(original.durationSeconds.toString()) }
    var transitionType by remember(original.id, original.versionNumber) { mutableStateOf(original.transitionType) }
    var status by remember(original.id, original.versionNumber) { mutableStateOf(original.status) }
    var mapLabel by remember(original.id, original.versionNumber) { mutableStateOf(original.mapLabel) }
    var altText by remember(original.id, original.versionNumber) { mutableStateOf(original.altText) }

    var activeTab by remember { mutableIntStateOf(0) }
    var showBookMenu by remember { mutableStateOf(false) }
    var scripturePreview by remember { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }
    var autoPkg by remember { mutableStateOf<AutoScenePackage?>(null) }
    var prophecyMatches by remember { mutableStateOf<List<CrossReferenceEntity>>(emptyList()) }
    var impactDialog by remember { mutableStateOf<Pair<SceneEntity, ImpactReport>?>(null) }
    var confirmOverwriteApproved by remember { mutableStateOf<SceneEntity?>(null) }

    var newHotspotLabel by remember { mutableStateOf("") }
    var newHotspotDesc by remember { mutableStateOf("") }

    fun buildCandidate(): SceneEntity = original.copy(
        title = title.trim().ifBlank { original.title },
        bookName = bookName,
        startChapter = startChapter.toIntOrNull()?.coerceAtLeast(1) ?: original.startChapter,
        startVerse = startVerse.toIntOrNull()?.coerceAtLeast(1) ?: original.startVerse,
        endChapter = endChapter.toIntOrNull()?.coerceAtLeast(1) ?: original.endChapter,
        endVerse = endVerse.toIntOrNull()?.coerceAtLeast(1) ?: original.endVerse,
        summary = summary,
        creatorInstruction = creatorInstruction,
        atmosphere = atmosphere,
        mainLocation = mainLocation,
        characters = characters,
        symbols = symbols,
        paletteKey = paletteKey,
        artworkKey = artworkKey,
        isProceduralVisual = artworkKey == "PROCEDURAL",
        visualStyleOverride = visualStyleOverride,
        cameraDirection = cameraDirection,
        movementStyle = movementStyle,
        narrationDraft = narrationDraft,
        durationSeconds = durationSeconds.toIntOrNull()?.coerceIn(15, 600) ?: original.durationSeconds,
        transitionType = transitionType,
        status = status,
        mapLabel = mapLabel.ifBlank { title.take(14) },
        altText = altText
    )

    // Auto-load real Scripture text from Room whenever reference changes
    LaunchedEffect(bookName, startChapter, startVerse, endChapter, endVerse) {
        val cand = buildCandidate()
        scripturePreview = viewModel.loadVersesForScene(cand)
        prophecyMatches = viewModel.discoverProphecies(cand)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column(modifier = Modifier.weight(1f)) {
                Text("SCENE EDITOR", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("v${original.versionNumber} • ${original.referenceLabel()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onPreview(original.id) }) {
                Icon(Icons.Filled.PlayArrow, "Preview scene", tint = MaterialTheme.colorScheme.secondary)
            }
            Button(
                onClick = {
                    val candidate = buildCandidate()
                    val report = viewModel.analyzeImpact(original, candidate)
                    if (original.status == "Published" || original.status == "Approved") {
                        confirmOverwriteApproved = candidate
                    } else if (report.hasAnyImpact) {
                        impactDialog = candidate to report
                    } else {
                        viewModel.saveScene(candidate, "Creator edit saved")
                    }
                },
                modifier = Modifier.padding(end = 6.dp).testTag("editor_save_button")
            ) {
                Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save")
            }
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("Details") })
            Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("Auto-Pkg") })
            Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("Prophecy") })
            Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("History") })
        }

        when (activeTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        // Book + Verse Range Picker
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = { showBookMenu = true },
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
                            ) {
                                Text("$bookName ▾", modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), color = MaterialTheme.colorScheme.primary)
                                DropdownMenu(expanded = showBookMenu, onDismissRequest = { showBookMenu = false }, modifier = Modifier.height(340.dp)) {
                                    books.forEach { b ->
                                        DropdownMenuItem(text = { Text(b.name) }, onClick = {
                                            bookName = b.name
                                            showBookMenu = false
                                        })
                                    }
                                }
                            }
                            OutlinedTextField(startChapter, { startChapter = it }, label = { Text("Ch") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(startVerse, { startVerse = it }, label = { Text("V1") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(endChapter, { endChapter = it }, label = { Text("Ch2") }, singleLine = true, modifier = Modifier.weight(1f))
                            OutlinedTextField(endVerse, { endVerse = it }, label = { Text("V2") }, singleLine = true, modifier = Modifier.weight(1f))
                        }
                    }

                    // Live auto-loaded Scripture preview
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    ContentTypeBadge(ContentLabel.SCRIPTURE)
                                    Text("${scripturePreview.size} KJV verse(s) auto-loaded from Room", style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    scripturePreview.take(2).joinToString(" ") { "${it.chapter}:${it.verse} ${it.text}" }
                                        .ifBlank { "No matching verses for that range." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4
                                )
                            }
                        }
                    }

                    item { OutlinedTextField(title, { title = it }, label = { Text("Scene Title") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(summary, { summary = it }, label = { Text("Summary") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(narrationDraft, { narrationDraft = it }, label = { Text("Creator Narration (labeled distinctly from Scripture)") }, minLines = 3, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(creatorInstruction, { creatorInstruction = it }, label = { Text("Creator Instruction") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(atmosphere, { atmosphere = it }, label = { Text("Atmosphere / Mood") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(mainLocation, { mainLocation = it }, label = { Text("Main Location") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(characters, { characters = it }, label = { Text("Characters (comma-separated)") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(symbols, { symbols = it }, label = { Text("Symbols (comma-separated)") }, modifier = Modifier.fillMaxWidth()) }

                    // Palette picker
                    item {
                        Text("COLOR PALETTE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ScenePalettes.all) { p ->
                                FilterChip(
                                    selected = paletteKey == p.key,
                                    onClick = { paletteKey = p.key },
                                    label = { Text(p.label) }
                                )
                            }
                        }
                    }

                    // Artwork source picker (honest Procedural label!)
                    item {
                        Text("VISUAL SOURCE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SceneArtworkKey.entries) { a ->
                                FilterChip(
                                    selected = artworkKey == a.name,
                                    onClick = { artworkKey = a.name },
                                    label = { Text(a.displayName) }
                                )
                            }
                        }
                    }

                    // Per-scene visual style override
                    item {
                        Text("STYLE OVERRIDE (empty = Global: ${prefs.globalVisualStyle.displayName})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = visualStyleOverride.isBlank(),
                                    onClick = { visualStyleOverride = "" },
                                    label = { Text("Use Global") }
                                )
                            }
                            items(VisualStyle.entries) { st ->
                                FilterChip(
                                    selected = visualStyleOverride == st.name,
                                    onClick = { visualStyleOverride = st.name },
                                    label = { Text(st.displayName.take(18)) }
                                )
                            }
                        }
                    }

                    // Publish Status
                    item {
                        Text("PUBLISH STATUS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SceneStatus.entries) { st ->
                                FilterChip(
                                    selected = status == st.displayName,
                                    onClick = { status = st.displayName },
                                    label = { Text(st.displayName) }
                                )
                            }
                        }
                    }

                    item { OutlinedTextField(cameraDirection, { cameraDirection = it }, label = { Text("Camera Direction") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(movementStyle, { movementStyle = it }, label = { Text("Movement / Ambient Motion") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(transitionType, { transitionType = it }, label = { Text("Transition") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(durationSeconds, { durationSeconds = it }, label = { Text("Watch Duration (s)") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(mapLabel, { mapLabel = it }, label = { Text("Map Label") }, modifier = Modifier.weight(1f))
                        }
                    }
                    item { OutlinedTextField(altText, { altText = it }, label = { Text("Alt Text / Accessibility") }, modifier = Modifier.fillMaxWidth()) }

                    // Hotspots list + quick add
                    item {
                        Text("HOTSPOTS (${hotspotsFlow.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        hotspotsFlow.forEach { hs ->
                            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${hs.label} (${hs.targetType})", style = MaterialTheme.typography.titleSmall)
                                        Text(hs.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    }
                                    IconButton(onClick = { viewModel.deleteHotspot(hs.id) }) {
                                        Icon(Icons.Filled.Delete, "Remove hotspot", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(newHotspotLabel, { newHotspotLabel = it }, label = { Text("Hotspot label") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(newHotspotDesc, { newHotspotDesc = it }, label = { Text("Meaning") }, modifier = Modifier.weight(1f))
                            IconButton(onClick = {
                                if (newHotspotLabel.isNotBlank()) {
                                    viewModel.addHotspot(
                                        HotspotEntity(
                                            sceneId = original.id,
                                            label = newHotspotLabel.trim(),
                                            symbolName = "star",
                                            xFraction = 0.5f,
                                            yFraction = 0.45f,
                                            targetType = "SYMBOL",
                                            description = newHotspotDesc.ifBlank { "Creator symbol note." },
                                            contentLabel = "Commentary"
                                        )
                                    )
                                    newHotspotLabel = ""
                                    newHotspotDesc = ""
                                }
                            }) {
                                Icon(Icons.Filled.Add, "Add hotspot", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    // Detours attached
                    item {
                        Text("ATTACHED DETOURS (${detoursFlow.size})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        detoursFlow.forEach { d ->
                            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${d.prophetName}: ${d.title}", style = MaterialTheme.typography.titleSmall)
                                        Text("${d.referenceLabel()} • ${d.portalType} • ${d.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    IconButton(onClick = { viewModel.deleteDetour(d.id) }) {
                                        Icon(Icons.Filled.Delete, "Remove detour", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                // Automatic Scene Package (Offline Rule-Based Generator)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ContentTypeBadge(ContentLabel.AUTO_SUGGESTION)
                                Text("Offline Scene Package Generator", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Builds a structured draft package from the bundled KJV verses, curated symbols lexicon, and visual palette templates. Never calls cloud AI and never auto-publishes unless you enable Auto-Publish in Settings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        scope.launch {
                                            autoPkg = viewModel.generateAutoPackage(buildCandidate())
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().testTag("editor_generate_package_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (autoPkg == null) "Generate Draft Package" else "Regenerate")
                                }
                            }
                        }
                    }
                    autoPkg?.let { pkg ->
                        item {
                            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(14.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Suggested Title: ${pkg.sceneTitle}", style = MaterialTheme.typography.titleSmall)
                                    Text("Environment: ${pkg.environment}", style = MaterialTheme.typography.bodySmall)
                                    Text("Visual Concept: ${pkg.visualConcept}", style = MaterialTheme.typography.bodySmall)
                                    Text("Characters: ${pkg.characters}", style = MaterialTheme.typography.bodySmall)
                                    Text("Symbols: ${pkg.symbols}", style = MaterialTheme.typography.bodySmall)
                                    Text("Narration Draft: ${pkg.narrationDraft}", style = MaterialTheme.typography.bodySmall)
                                    Text("External Image Prompt: ${pkg.visualPromptText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Alt Text: ${pkg.altText}", style = MaterialTheme.typography.bodySmall)
                                    if (pkg.contentWarning.isNotBlank()) {
                                        Text("Content Warning: ${pkg.contentWarning}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = {
                                            title = pkg.sceneTitle
                                            summary = pkg.summary
                                            characters = pkg.characters
                                            symbols = pkg.symbols
                                            paletteKey = pkg.paletteKey
                                            artworkKey = pkg.artworkKey
                                            cameraDirection = pkg.cameraMovement
                                            narrationDraft = pkg.narrationDraft
                                            altText = pkg.altText
                                            mapLabel = pkg.mapLabel
                                            status = if (prefs.autoPublishEnabled) "Published" else "Auto-Generated"
                                            autoPkg = null
                                            activeTab = 0
                                            viewModel.showMessage("Applied Auto Scene Package to editor draft.")
                                        }, modifier = Modifier.weight(1f)) { Text("Approve & Apply") }
                                        OutlinedButton(onClick = { autoPkg = null }, modifier = Modifier.weight(1f)) { Text("Reject") }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // Automatic Prophecy Discovery (Curated Room Cross-References)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Curated Cross-References (${prophecyMatches.size})", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            "Strictly sourced from bundled offline cross-reference data. Debated connections are clearly labeled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(prophecyMatches, key = { it.id }) { ref ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("${ref.prophetName} • ${ref.targetRefLabel()}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    StatusPill(ref.label)
                                }
                                Text("Confidence: ${ref.confidence} • Status: ${ref.reviewStatus}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(ref.explanation, style = MaterialTheme.typography.bodySmall)
                                Text("Source: ${ref.sourceNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.acceptCrossRef(ref, original.id) }) { Text("Accept as Detour") }
                                    OutlinedButton(onClick = { viewModel.updateCrossRefStatus(ref.id, "Saved") }) { Text("Save") }
                                    TextButton(onClick = { viewModel.updateCrossRefStatus(ref.id, "Rejected") }) { Text("Reject") }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // Version History
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.History, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Version History (${versions.size})", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                    items(versions, key = { it.id }) { v ->
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Version v${v.versionNumber}", style = MaterialTheme.typography.titleSmall)
                                        StatusPill(v.status)
                                    }
                                    Text(v.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(onClick = { viewModel.restoreVersion(v) }) { Text("Restore") }
                            }
                        }
                    }
                }
            }
        }
    }

    // Overwrite Approved/Published confirmation dialog
    confirmOverwriteApproved?.let { cand ->
        AlertDialog(
            onDismissRequest = { confirmOverwriteApproved = null },
            title = { Text("Update ${original.status} Scene?") },
            text = { Text("This scene is marked ${original.status}. A version snapshot (v${original.versionNumber}) will be preserved in History so you can restore anytime.") },
            confirmButton = {
                Button(onClick = {
                    confirmOverwriteApproved = null
                    val report = viewModel.analyzeImpact(original, cand)
                    if (report.hasAnyImpact) impactDialog = cand to report
                    else viewModel.saveScene(cand, "Updated ${original.status} scene")
                }) { Text("Continue & Check Impact") }
            },
            dismissButton = { TextButton(onClick = { confirmOverwriteApproved = null }) { Text("Cancel") } }
        )
    }

    // Edit Impact Report dialog
    impactDialog?.let { (cand, report) ->
        AlertDialog(
            onDismissRequest = { impactDialog = null },
            title = { Text("Edit Propagation Impact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("• Visual: ${report.affectedVisual}", style = MaterialTheme.typography.bodySmall)
                    Text("• Narration: ${report.affectedNarration}", style = MaterialTheme.typography.bodySmall)
                    Text("• Symbols: ${report.affectedSymbols}", style = MaterialTheme.typography.bodySmall)
                    Text("• Detours: ${report.affectedDetours}", style = MaterialTheme.typography.bodySmall)
                    Text("• Map Label: ${report.affectedMapLabel}", style = MaterialTheme.typography.bodySmall)
                    Text("• Transition: ${report.affectedTransition}", style = MaterialTheme.typography.bodySmall)
                    Text("• Connected: ${report.connectedScenes}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveScene(cand.copy(status = if (cand.status == "Published") "Published" else "Creator-Edited"), ImpactApplyOption.UPDATE_ALL.label)
                    impactDialog = null
                }) { Text("Update All") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        viewModel.saveScene(original.copy(paletteKey = cand.paletteKey, artworkKey = cand.artworkKey, isProceduralVisual = cand.isProceduralVisual), ImpactApplyOption.VISUAL_ONLY.label)
                        impactDialog = null
                    }) { Text("Visual Only") }
                    TextButton(onClick = {
                        viewModel.saveScene(original.copy(narrationDraft = cand.narrationDraft), ImpactApplyOption.NARRATION_ONLY.label)
                        impactDialog = null
                    }) { Text("Narration Only") }
                }
            }
        )
    }
}
