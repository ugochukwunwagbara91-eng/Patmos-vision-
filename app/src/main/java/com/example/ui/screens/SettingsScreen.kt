package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.VisualStyle
import com.example.ui.PatmosViewModel

@Composable
fun SettingsScreen(viewModel: PatmosViewModel) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val meta by viewModel.journeyMeta.collectAsStateWithLifecycle()
    val verification by viewModel.verificationReport.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                "SETTINGS & ABOUT",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.4.sp),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "Offline configuration, accessibility, backup & Bible verification",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Creator Mode
            item {
                SettingsCard("Creator Controls") {
                    ToggleRow(
                        title = "Creator Mode",
                        subtitle = "Unlock scene editing, reordering, auto-packages, prophecy discovery, and Visual Bible.",
                        checked = prefs.creatorModeEnabled,
                        onCheckedChange = { viewModel.setCreatorMode(it) },
                        testTag = "settings_creator_mode_switch"
                    )
                    ToggleRow(
                        title = "Auto-Publish Drafts",
                        subtitle = "OFF by default. When off, auto-generated packages require creator review first.",
                        checked = prefs.autoPublishEnabled,
                        onCheckedChange = { viewModel.setAutoPublish(it) },
                        testTag = "settings_autopublish_switch"
                    )
                }
            }

            // Global Visual Style
            item {
                SettingsCard("Global Visual Style") {
                    Text(
                        prefs.globalVisualStyle.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VisualStyle.entries) { st ->
                            FilterChip(
                                selected = prefs.globalVisualStyle == st,
                                onClick = { viewModel.setVisualStyle(st) },
                                label = { Text(st.displayName) },
                                modifier = Modifier.testTag("style_chip_${st.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Accessibility
            item {
                SettingsCard("Accessibility") {
                    Text("Scripture & UI Text Size: ${(prefs.fontScale * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = prefs.fontScale,
                        onValueChange = { viewModel.setFontScale(it) },
                        valueRange = 0.85f..1.45f
                    )
                    ToggleRow(
                        title = "High Contrast",
                        subtitle = "Crisp black background with pure white & bright gold accents.",
                        checked = prefs.highContrast,
                        onCheckedChange = { viewModel.setHighContrast(it) },
                        testTag = "settings_high_contrast_switch"
                    )
                    ToggleRow(
                        title = "Animations",
                        subtitle = "ON by default. Enables slow Ken Burns zoom/pan and scene effects (stars, water, rays, smoke, incense, lamp flicker).",
                        checked = prefs.animationsEnabled,
                        onCheckedChange = { viewModel.setAnimationsEnabled(it) },
                        testTag = "settings_animations_switch"
                    )
                    ToggleRow(
                        title = "Reduce Motion",
                        subtitle = "Stops drifting clouds, light rays, and particle motion.",
                        checked = prefs.reduceMotion,
                        onCheckedChange = { viewModel.setReduceMotion(it) },
                        testTag = "settings_reduce_motion_switch"
                    )
                    ToggleRow(
                        title = "Ambient Visual Layers",
                        subtitle = "Layered light rays, stars, waves, and glowing dust motes.",
                        checked = prefs.ambientVisualsEnabled,
                        onCheckedChange = { viewModel.setAmbientVisuals(it) },
                        testTag = "settings_ambient_visuals_switch"
                    )
                }
            }

            // Audio & TTS
            item {
                SettingsCard("Offline Voice & Audio") {
                    Text(
                        stringResource(R.string.settings_ambient_honest_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("TTS Status: ${ttsState.statusMessage}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Speech Speed: ${"%.2f".format(prefs.ttsSpeed)}x", style = MaterialTheme.typography.titleSmall)
                    Slider(value = prefs.ttsSpeed, onValueChange = { viewModel.setTtsSpeed(it) }, valueRange = 0.5f..1.8f)
                    Text("Narration Volume: ${(prefs.narrationVolume * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(value = prefs.narrationVolume, onValueChange = { viewModel.setNarrationVolume(it) }, valueRange = 0f..1f)
                    Text("Ambient Layer Gain (visual-only build): ${(prefs.ambientVolume * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    Slider(value = prefs.ambientVolume, onValueChange = { viewModel.setAmbientVolume(it) }, valueRange = 0f..1f)
                    ToggleRow("Show Captions / Transcript", "Display spoken text beneath TTS controls.", prefs.showCaptions, { viewModel.setShowCaptions(it) }, "settings_captions_switch")
                    ToggleRow("Mute Voice Narration", "Silence device TTS playback.", prefs.isMuted, { viewModel.setMuted(it) }, "settings_mute_switch")
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = {
                            viewModel.ttsManager.speak(
                                "I John, who also am your brother, was in the isle that is called Patmos, for the word of God.",
                                "Voice Test"
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("settings_test_tts_button")
                    ) {
                        Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Test Offline Voice")
                    }
                }
            }

            // Backup & Export (zero-permission SAF file picker)
            item {
                SettingsCard("Backup, Export & Restore") {
                    Text(
                        "Export your entire journey order, custom scenes, detours, notes, bookmarks, and progress to a JSON file, or restore anytime completely offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("patmos_vision_backup.json") },
                            modifier = Modifier.weight(1f).testTag("settings_export_button")
                        ) {
                            Icon(Icons.Filled.Download, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.weight(1f).testTag("settings_import_button")
                        ) {
                            Icon(Icons.Filled.Upload, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import JSON")
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reset Progress")
                    }
                }
            }

            // About & Complete Bible Verification
            item {
                SettingsCard("About & Bundled Bible Verification") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            if (meta?.bibleVerified == true) Icons.Filled.Verified else Icons.Filled.ErrorOutline,
                            contentDescription = "Verification status",
                            tint = if (meta?.bibleVerified == true) Color(0xFF5FC7A6) else MaterialTheme.colorScheme.error
                        )
                        Text(
                            if (meta?.bibleVerified == true) "COMPLETE BIBLE VERIFIED OFFLINE" else "VERIFICATION NEEDED",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (meta?.bibleVerified == true) Color(0xFF5FC7A6) else MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Translation: ${meta?.bibleTranslation ?: "KJV (Public Domain)"}", style = MaterialTheme.typography.bodySmall)
                    Text("Books Loaded: ${meta?.bibleBooksCount ?: 0} / 66", style = MaterialTheme.typography.bodySmall)
                    Text("Chapters Loaded: ${meta?.bibleChaptersCount ?: 0} / 1,189", style = MaterialTheme.typography.bodySmall)
                    Text("Verses Loaded: ${meta?.bibleVersesCount ?: 0} / 31,102", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(10.dp))
                    Text("Required Test Verses:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    verification.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (item.passed) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                null,
                                tint = if (item.passed) Color(0xFF5FC7A6) else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.reference, style = MaterialTheme.typography.labelMedium)
                                Text(
                                    item.actualText.ifBlank { "Missing" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.reverifyBible() },
                        modifier = Modifier.fillMaxWidth().testTag("settings_reverify_bible_button")
                    ) {
                        Text("Re-verify All 8 Test Verses")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Patmos Vision operates 100% offline. No internet, no API keys, no ads, no cloud AI. Auto-suggestions and cross-references use bundled curated offline data.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Pilgrimage Progress?") },
            text = { Text("All scene completion checkmarks will be cleared. Notes, bookmarks, and creator edits remain safe.") },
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
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp), color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
