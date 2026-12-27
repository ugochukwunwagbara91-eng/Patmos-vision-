package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.NoteEntity
import com.example.data.model.ContentLabel
import com.example.ui.PatmosViewModel
import com.example.ui.components.ContentTypeBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: PatmosViewModel,
    onOpenScene: (Long) -> Unit,
    onOpenDetour: (Long) -> Unit
) {
    val context = LocalContext.current
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val scenes by viewModel.activeScenes.collectAsStateWithLifecycle()
    val progressList by viewModel.progressList.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val filteredBookmarks = remember(bookmarks, search) {
        if (search.isBlank()) bookmarks else bookmarks.filter {
            it.title.contains(search, true) || it.referenceLabel.contains(search, true) || it.noteExcerpt.contains(search, true)
        }
    }
    val filteredNotes = remember(notes, search) {
        if (search.isBlank()) notes else notes.filter {
            it.referenceLabel.contains(search, true) || it.body.contains(search, true)
        }
    }

    val completedIds = remember(progressList) { progressList.filter { it.isCompleted }.map { it.sceneId }.toSet() }
    val completedCount = scenes.count { it.id in completedIds }
    val ratio = if (scenes.isNotEmpty()) completedCount.toFloat() / scenes.size.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "JOURNAL & NOTES",
                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${bookmarks.size} bookmarks • ${notes.size} notes • $completedCount/${scenes.size} scenes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selectedTab == 1) {
                IconButton(onClick = { showAddNoteDialog = true }, modifier = Modifier.testTag("journal_add_note_button")) {
                    Icon(Icons.Filled.Add, "New note", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Bookmarks") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Notes") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Progress") })
        }

        if (selectedTab != 2) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (selectedTab == 0) "Search bookmarks…" else "Search personal notes…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredBookmarks.isEmpty()) {
                        item {
                            EmptyJournalState(Icons.Filled.Bookmark, "No bookmarks yet", "Tap the bookmark icon on any scene, detour, or Bible verse to save it here.")
                        }
                    } else {
                        items(filteredBookmarks, key = { it.id }) { b ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    when {
                                        b.detourId != null -> onOpenDetour(b.detourId)
                                        b.sceneId != null -> onOpenScene(b.sceneId)
                                    }
                                }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.referenceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(b.title, style = MaterialTheme.typography.titleMedium)
                                        if (b.noteExcerpt.isNotBlank()) {
                                            Text(b.noteExcerpt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                        }
                                    }
                                    IconButton(onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${b.title} (${b.referenceLabel})\n${b.noteExcerpt}\n— Patmos Vision")
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share Bookmark"))
                                    }) {
                                        Icon(Icons.Filled.Share, "Share bookmark", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { viewModel.deleteBookmark(b.id) }) {
                                        Icon(Icons.Filled.Delete, "Delete bookmark", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (filteredNotes.isEmpty()) {
                        item {
                            EmptyJournalState(Icons.Filled.EditNote, "No personal notes yet", "Write reflections inside any scene or tap + above to create a note.")
                        }
                    } else {
                        items(filteredNotes, key = { it.id }) { n ->
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth().clickable { editingNote = n }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            ContentTypeBadge(ContentLabel.USER_NOTES)
                                            Text(n.referenceLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                val share = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, "Patmos Vision Note (${n.referenceLabel}):\n${n.body}")
                                                }
                                                context.startActivity(Intent.createChooser(share, "Share Note"))
                                            }) {
                                                Icon(Icons.Filled.Share, "Share note", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { viewModel.deleteNote(n.id) }) {
                                                Icon(Icons.Filled.Delete, "Delete note", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(n.body, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Pilgrimage Completion", style = MaterialTheme.typography.titleMedium)
                                Text("$completedCount of ${scenes.size} scenes completed (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(
                                    onClick = { showResetConfirm = true },
                                    modifier = Modifier.fillMaxWidth().testTag("journal_reset_progress_button")
                                ) {
                                    Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reset Progress")
                                }
                            }
                        }
                    }
                    items(scenes, key = { it.id }) { s ->
                        val done = s.id in completedIds
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenScene(s.id) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    if (done) "Completed" else "Pending",
                                    tint = if (done) Color(0xFF5FC7A6) else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, style = MaterialTheme.typography.titleSmall)
                                    Text(s.referenceLabel(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(if (done) "Done" else "Open", style = MaterialTheme.typography.labelSmall, color = if (done) Color(0xFF5FC7A6) else MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddNoteDialog || editingNote != null) {
        var refText by remember(editingNote) { mutableStateOf(editingNote?.referenceLabel ?: "Revelation 1:9") }
        var bodyText by remember(editingNote) { mutableStateOf(editingNote?.body ?: "") }
        AlertDialog(
            onDismissRequest = {
                showAddNoteDialog = false
                editingNote = null
            },
            title = { Text(if (editingNote == null) "New Personal Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = refText, onValueChange = { refText = it }, label = { Text("Reference") }, singleLine = true)
                    OutlinedTextField(value = bodyText, onValueChange = { bodyText = it }, label = { Text("Reflection") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (editingNote == null) {
                        viewModel.addNote(null, null, refText.ifBlank { "General Note" }, bodyText)
                    } else {
                        viewModel.updateNote(editingNote!!.copy(referenceLabel = refText, body = bodyText))
                    }
                    showAddNoteDialog = false
                    editingNote = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAddNoteDialog = false
                    editingNote = null
                }) { Text("Cancel") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Pilgrimage Progress?") },
            text = { Text("This clears completed scene checkmarks and returns your resume pointer to Scene 1. Your bookmarks, notes, and custom scenes will be kept.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.resetProgress()
                        showResetConfirm = false
                    }
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun EmptyJournalState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.size(44.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
