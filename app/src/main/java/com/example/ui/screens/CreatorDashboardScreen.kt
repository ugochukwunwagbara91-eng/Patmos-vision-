package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.SceneEntity
import com.example.data.model.ContentLabel
import com.example.engine.CreatorCommandPreview
import com.example.ui.PatmosViewModel
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.StatusPill

@Composable
fun CreatorDashboardScreen(
    viewModel: PatmosViewModel,
    onEditScene: (Long) -> Unit,
    onPreviewScene: (Long) -> Unit,
    onOpenVisualBible: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val scenes by viewModel.scenes.collectAsStateWithLifecycle()
    val commandPreview by viewModel.commandPreview.collectAsStateWithLifecycle()

    var commandText by remember { mutableStateOf("") }
    var selectedForCommand by remember { mutableStateOf<SceneEntity?>(null) }
    var confirmDelete by remember { mutableStateOf<SceneEntity?>(null) }

    if (!prefs.creatorModeEnabled) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(16.dp))
            Text("CREATOR STUDIO", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(8.dp))
            Text(
                "Creator Mode is currently off so the pilgrimage remains uncluttered. Enable it in Settings (or below) to edit passages, reorder scenes, build prophetic detours, run local command previews, and inspect the Visual Bible.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { viewModel.setCreatorMode(true) },
                modifier = Modifier.fillMaxWidth().testTag("enable_creator_mode_button")
            ) {
                Text("Enable Creator Mode")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text("Open Settings")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "CREATOR STUDIO",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${scenes.size} scenes • Exact creator order saved offline • Auto-publish: ${if (prefs.autoPublishEnabled) "ON" else "OFF"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(onClick = onOpenVisualBible, modifier = Modifier.testTag("creator_visual_bible_button")) {
                Icon(Icons.Filled.Palette, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Visual Bible")
            }
        }

        // Quick Add Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val draft = SceneEntity(
                        orderIndex = scenes.size,
                        title = "New Scene Draft",
                        stageNumber = scenes.size + 1,
                        stageLabel = "New Stage",
                        bookName = "Revelation",
                        startChapter = 1,
                        startVerse = 1,
                        endChapter = 1,
                        endVerse = 8,
                        summary = "Draft passage scene — open Auto-Generate Package or edit manually.",
                        status = "Draft",
                        artworkKey = "PROCEDURAL",
                        isProceduralVisual = true,
                        mapLabel = "New"
                    )
                    viewModel.saveScene(draft, "Created new scene draft") { id -> onEditScene(id) }
                },
                modifier = Modifier.weight(1f).testTag("creator_add_scene_button")
            ) {
                Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Passage")
            }
            OutlinedButton(
                onClick = {
                    val trans = SceneEntity(
                        orderIndex = scenes.size,
                        title = "Pilgrimage Pause & Transition",
                        stageNumber = scenes.size + 1,
                        stageLabel = "Transition",
                        bookName = "Revelation",
                        startChapter = 1,
                        startVerse = 1,
                        endChapter = 1,
                        endVerse = 1,
                        summary = "Reflective bridge between visions.",
                        status = "Draft",
                        isTransitionScene = true,
                        customTransitionText = "Pause here. Breathe slowly before stepping into the next vision.",
                        paletteKey = "violet_dawn",
                        artworkKey = "PROCEDURAL",
                        isProceduralVisual = true,
                        mapLabel = "Pause"
                    )
                    viewModel.saveScene(trans, "Created transition scene") { id -> onEditScene(id) }
                },
                modifier = Modifier.weight(1f).testTag("creator_add_transition_button")
            ) {
                Text("Transition")
            }
        }

        // Local Natural Language Creator Command Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Terminal, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text("Local Command Bar (Keyword Parser — No Cloud AI)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = commandText,
                        onValueChange = { commandText = it },
                        placeholder = { Text("e.g. Move Revelation 12 before Revelation 6") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("creator_command_input")
                    )
                    Button(
                        onClick = {
                            val target = selectedForCommand ?: scenes.firstOrNull()
                            viewModel.previewCreatorCommand(commandText, target)
                        },
                        modifier = Modifier.testTag("creator_command_run_button")
                    ) {
                        Text("Preview")
                    }
                }
            }
        }

        // Scene order list
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(scenes, key = { _, s -> s.id }) { idx, scene ->
                val isSelected = selectedForCommand?.id == scene.id
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 0.8.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth().clickable { selectedForCommand = scene }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("#${idx + 1}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(scene.referenceLabel(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    StatusPill(scene.status)
                                    if (scene.isProceduralVisual) ContentTypeBadge(ContentLabel.PROCEDURAL_VISUAL)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    scene.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "v${scene.versionNumber} • ${scene.paletteKey} • ${if (scene.isTransitionScene) "Transition" else "Passage"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { viewModel.moveScene(scene.id, -1) },
                                    enabled = idx > 0,
                                    modifier = Modifier.testTag("creator_move_up_${idx}")
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, "Move up", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.moveScene(scene.id, 1) },
                                    enabled = idx < scenes.lastIndex,
                                    modifier = Modifier.testTag("creator_move_down_${idx}")
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, "Move down", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row {
                                IconButton(onClick = { onEditScene(scene.id) }, modifier = Modifier.testTag("creator_edit_${idx}")) {
                                    Icon(Icons.Filled.Edit, "Edit scene", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onPreviewScene(scene.id) }) {
                                    Icon(Icons.Filled.PlayArrow, "Preview scene", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { viewModel.duplicateScene(scene.id) }) {
                                    Icon(Icons.Filled.ContentCopy, "Duplicate scene", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.splitScene(scene.id, 2) }) {
                                    Icon(Icons.Filled.CallSplit, "Split passage in two", modifier = Modifier.size(18.dp))
                                }
                                if (idx < scenes.lastIndex) {
                                    IconButton(onClick = { viewModel.combineWithNext(scene.id) }) {
                                        Icon(Icons.Filled.CallMerge, "Combine with next", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            IconButton(onClick = { confirmDelete = scene }) {
                                Icon(Icons.Filled.Delete, "Delete scene", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Command preview confirmation dialog
    commandPreview?.let { preview ->
        val isUnrecognized = preview is CreatorCommandPreview.Unrecognized
        AlertDialog(
            onDismissRequest = { viewModel.dismissCommandPreview() },
            title = { Text(if (isUnrecognized) "Command Not Understood" else "Preview Proposed Change") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("\"${preview.rawCommand}\"", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(preview.summary, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                if (!isUnrecognized) {
                    Button(onClick = {
                        viewModel.applyCommandPreview(preview)
                        commandText = ""
                    }) { Text("Apply Change") }
                } else {
                    Button(onClick = { viewModel.dismissCommandPreview() }) { Text("OK") }
                }
            },
            dismissButton = {
                if (!isUnrecognized) {
                    TextButton(onClick = { viewModel.dismissCommandPreview() }) { Text("Cancel") }
                }
            }
        )
    }

    // Delete confirm dialog
    confirmDelete?.let { s ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete '${s.title}'?") },
            text = { Text("This removes the scene, its hotspots, detours, and version history permanently from local storage.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.deleteScene(s.id)
                        confirmDelete = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Cancel") } }
        )
    }
}
