package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.db.BibleVerseEntity
import com.example.data.model.AppMode
import com.example.data.model.ContentLabel
import com.example.ui.PatmosViewModel
import com.example.ui.components.BreadcrumbBar
import com.example.ui.components.ContentTypeBadge
import com.example.ui.components.ProceduralSceneVisual

@Composable
fun DetourScreen(
    detourId: Long,
    viewModel: PatmosViewModel,
    onReturnToPatmos: (sceneId: Long) -> Unit
) {
    val detours by viewModel.detours.collectAsStateWithLifecycle()
    val scenes by viewModel.scenes.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()

    val detour = detours.firstOrNull { it.id == detourId } ?: return
    val parentScene = scenes.firstOrNull { it.id == detour.returnSceneId }
    val isBookmarked = remember(bookmarks, detour.id) { bookmarks.any { it.detourId == detour.id } }

    var verses by remember(detour.id) { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }

    BackHandler {
        viewModel.ttsManager.stop()
        viewModel.clearDetourReturn()
        onReturnToPatmos(detour.returnSceneId)
    }

    LaunchedEffect(detour.id) {
        verses = viewModel.loadVersesForDetour(detour)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        ProceduralSceneVisual(
            paletteKey = detour.paletteKey,
            artworkKey = detour.artworkKey,
            symbols = detour.symbols.split(",").map { it.trim() },
            contentDescription = detour.altText.ifBlank { detour.visualEnvironment },
            mode = AppMode.WALK,
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar with Breadcrumbs
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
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
                        viewModel.clearDetourReturn()
                        onReturnToPatmos(detour.returnSceneId)
                    },
                    modifier = Modifier.testTag("detour_top_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Return to Patmos Vision", tint = Color.White)
                }

                Column(
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "PROPHETIC DETOUR • ${detour.portalType.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    BreadcrumbBar(
                        listOf(
                            "PATMOS VISION",
                            parentScene?.stageLabel ?: "Scene",
                            detour.prophetName,
                            detour.referenceLabel()
                        )
                    )
                }

                IconButton(
                    onClick = {
                        viewModel.toggleBookmark(
                            sceneId = detour.returnSceneId,
                            detourId = detour.id,
                            refLabel = detour.referenceLabel(),
                            title = detour.title,
                            excerpt = detour.connectionExplanation.take(90)
                        )
                    }
                ) {
                    Icon(
                        if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        "Bookmark detour",
                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else Color.White
                    )
                }
            }
        }

        // Main Detour Reading Surface + Persistent Return Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = detour.prophetName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = detour.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = detour.setting,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Connection explanation with honest badge
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ContentTypeBadge(ContentLabel.COMMENTARY)
                                    Text(
                                        detour.connectionLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(detour.connectionExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }

                    // Creator narration (never presented as invented prophet dialogue!)
                    if (detour.narration.isNotBlank()) {
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        ContentTypeBadge(ContentLabel.CREATOR_NARRATION)
                                        IconButton(
                                            onClick = {
                                                if (ttsState.isSpeaking) {
                                                    viewModel.ttsManager.stop()
                                                } else {
                                                    val text = "${detour.title}. ${detour.narration}. ${verses.joinToString(" ") { it.text }}"
                                                    viewModel.ttsManager.speak(text, detour.referenceLabel())
                                                }
                                            }
                                        ) {
                                            Icon(
                                                if (ttsState.isSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                "Play detour narration",
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    Text(
                                        detour.narration,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Exact bundled Scripture
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ContentTypeBadge(ContentLabel.SCRIPTURE)
                            Text("${detour.referenceLabel()} (KJV)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(verses, key = { it.id }) { v ->
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.secondary,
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
            }

            Spacer(Modifier.height(10.dp))

            // Persistent RETURN TO PATMOS VISION button
            Button(
                onClick = {
                    viewModel.ttsManager.stop()
                    viewModel.clearDetourReturn()
                    onReturnToPatmos(detour.returnSceneId)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("return_to_patmos_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_return_patmos),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp)
                )
            }
        }
    }
}
