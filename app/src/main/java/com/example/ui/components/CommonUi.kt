package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ContentLabel
import com.example.engine.TtsState

@Composable
fun ContentTypeBadge(
    label: ContentLabel,
    modifier: Modifier = Modifier
) {
    val bgColor = when (label) {
        ContentLabel.SCRIPTURE -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f)
        ContentLabel.CREATOR_NARRATION -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.90f)
        ContentLabel.COMMENTARY -> Color(0xFF283246)
        ContentLabel.INTERPRETATION -> Color(0xFF3A2C47)
        ContentLabel.USER_NOTES -> Color(0xFF223D37)
        ContentLabel.AUTO_SUGGESTION -> Color(0xFF423218)
        ContentLabel.PROCEDURAL_VISUAL -> Color(0xFF25323E)
    }
    val textColor = when (label) {
        ContentLabel.SCRIPTURE -> MaterialTheme.colorScheme.primary
        ContentLabel.CREATOR_NARRATION -> MaterialTheme.colorScheme.secondary
        ContentLabel.USER_NOTES -> Color(0xFF9BE0C8)
        ContentLabel.AUTO_SUGGESTION -> Color(0xFFF3CF82)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(6.dp))
            .border(0.75.dp, textColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.displayName.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.9.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val color = when (status) {
        "Published" -> Color(0xFF5FC7A6)
        "Approved" -> Color(0xFF81B4EC)
        "Creator-Edited" -> MaterialTheme.colorScheme.primary
        "Auto-Generated" -> Color(0xFFBB9CE8)
        "Archived" -> MaterialTheme.colorScheme.outline
        else -> Color(0xFFE0B46C)
    }
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
fun BreadcrumbBar(
    segments: List<String>,
    modifier: Modifier = Modifier
) {
    Text(
        text = segments.joinToString("  ›  "),
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 0.8.sp,
            fontWeight = FontWeight.SemiBold
        ),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun CompactTtsBar(
    ttsState: TtsState,
    showCaption: Boolean,
    onPlayPause: () -> Unit,
    onReplay: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPlayPause,
                        modifier = Modifier.testTag("tts_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (ttsState.isSpeaking) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (ttsState.isSpeaking) "Pause narration" else "Play narration",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(
                        onClick = onReplay,
                        modifier = Modifier.testTag("tts_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay,
                            contentDescription = "Replay narration",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = if (ttsState.currentLabel.isNotEmpty()) ttsState.currentLabel else "Offline Voice",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${"%.2f".format(ttsState.speed)}x • ${ttsState.statusMessage}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("tts_mute_button")
                ) {
                    Icon(
                        imageVector = if (ttsState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (ttsState.isMuted) "Unmute narration" else "Mute narration",
                        tint = if (ttsState.isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (showCaption && ttsState.currentCaption.isNotBlank()) {
                Text(
                    text = ttsState.currentCaption,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Text("Speed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = ttsState.speed,
                    onValueChange = onSpeedChange,
                    valueRange = 0.6f..1.6f,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                Text("${"%.1f".format(ttsState.speed)}x", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
