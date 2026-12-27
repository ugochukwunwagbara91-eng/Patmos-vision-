package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.db.BibleVerseEntity
import com.example.data.seed.PortalCorner
import com.example.data.seed.ProphecyConnectionType
import com.example.data.seed.ProphetPortal
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.LocalPatmosVisualConfig

private val AntiqueGold = Color(0xFFD9B66C)
private val MidnightMedallion = Color(0xFF0C121E)

/**
 * Renders faded antique-gold circular prophet medallions in the upper left / right corners
 * beneath the top chrome so they never cover the central subject, title, Scripture, or buttons.
 */
@Composable
fun ProphetPortalCornerRow(
    portals: List<ProphetPortal>,
    visitedIds: Set<String>,
    onSelectPortal: (ProphetPortal) -> Unit,
    modifier: Modifier = Modifier
) {
    if (portals.isEmpty()) return

    val leftPortals = remember(portals) { portals.filter { it.corner == PortalCorner.TOP_LEFT } }
    val rightPortals = remember(portals) { portals.filter { it.corner == PortalCorner.TOP_RIGHT } }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            leftPortals.forEach { portal ->
                ProphetPortalMedallion(
                    portal = portal,
                    isVisited = portal.id in visitedIds,
                    onClick = { onSelectPortal(portal) },
                    modifier = Modifier.testTag("prophet_portal_${portal.id}")
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            rightPortals.forEach { portal ->
                ProphetPortalMedallion(
                    portal = portal,
                    isVisited = portal.id in visitedIds,
                    onClick = { onSelectPortal(portal) },
                    modifier = Modifier.testTag("prophet_portal_${portal.id}")
                )
            }
        }
    }
}

@Composable
private fun ProphetPortalMedallion(
    portal: ProphetPortal,
    isVisited: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalPatmosVisualConfig.current
    val animate = config.animationsEnabled && !config.reduceMotion

    val pulse by if (animate) {
        rememberInfiniteTransition(label = "prophet_glow").animateFloat(
            initialValue = 0.25f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "glow_alpha"
        )
    } else {
        remember { mutableFloatStateOf(0.42f) }
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .widthIn(max = 98.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(62.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft pulsing antique-gold halo integrated into the background
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AntiqueGold.copy(alpha = pulse * 0.65f),
                            AntiqueGold.copy(alpha = pulse * 0.18f),
                            Color.Transparent
                        )
                    )
                )
            }

            // Semi-transparent circular portrait medallion
            ProphetPortraitCircle(
                portal = portal,
                size = 50.dp,
                alpha = if (isVisited) 0.92f else 0.78f
            )

            // Visited checkmark badge (saved persistently offline)
            if (isVisited) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 2.dp)
                        .size(18.dp)
                        .background(MidnightMedallion, CircleShape)
                        .border(1.dp, Color(0xFF5FC7A6), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Prophecy visited",
                        tint = Color(0xFF5FC7A6),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Surface(
            color = MidnightMedallion.copy(alpha = 0.78f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(0.6.dp, AntiqueGold.copy(alpha = 0.45f))
        ) {
            Text(
                text = portal.badgeLabel(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp
                ),
                color = AntiqueGold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun ProphetPortraitCircle(
    portal: ProphetPortal,
    size: Dp,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val borderBrush = Brush.linearGradient(
        listOf(
            AntiqueGold.copy(alpha = 0.95f),
            Color(0xFF8C6D32).copy(alpha = 0.75f),
            AntiqueGold.copy(alpha = 0.85f)
        )
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MidnightMedallion)
            .border(1.5.dp, borderBrush, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (portal.portraitRes != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(portal.portraitRes) else null
            AsyncImage(
                model = portal.portraitRes,
                contentDescription = "${portal.prophetName} portrait",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(alpha)
            )
        } else {
            // Reverent antique-gold engraved monogram medallion for books/prophets without portrait asset
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF282015),
                            MidnightMedallion
                        )
                    )
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(alpha)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = AntiqueGold.copy(alpha = 0.7f),
                    modifier = Modifier.size(size * 0.22f)
                )
                Text(
                    text = portal.monogram,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = (size.value * 0.30f).sp,
                    color = AntiqueGold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProphecyPanelSheet(
    portal: ProphetPortal,
    isVisited: Boolean,
    loadOtVerses: suspend (String, Int, Int, Int, Int) -> List<BibleVerseEntity>,
    onReturnToScene: () -> Unit
) {
    var verses by remember(portal.id) { mutableStateOf<List<BibleVerseEntity>>(emptyList()) }

    LaunchedEffect(portal.id) {
        verses = loadOtVerses(
            portal.otBook,
            portal.otChapter,
            portal.otStartVerse,
            portal.otChapter,
            portal.otEndVerse
        )
    }

    val badgeColor = when (portal.connectionType) {
        ProphecyConnectionType.PROPHECY -> Color(0xFFE6C275)
        ProphecyConnectionType.ECHO -> Color(0xFF7EC8D9)
        ProphecyConnectionType.PATTERN -> Color(0xFFB5A0DF)
    }

    ModalBottomSheet(
        onDismissRequest = onReturnToScene,
        containerColor = Color(0xFF101624)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Medallion + Name + Type badge + Visited check
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ProphetPortraitCircle(portal = portal, size = 66.dp, alpha = 1f)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = badgeColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = portal.connectionType.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = badgeColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        if (isVisited) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = "Visited",
                                    tint = Color(0xFF5FC7A6),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    "Visited",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF5FC7A6)
                                )
                            }
                        }
                    }
                    Text(
                        text = portal.prophetName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "${portal.otReferenceLabel()} (KJV)",
                        style = MaterialTheme.typography.labelMedium,
                        color = AntiqueGold
                    )
                }
            }

            // Exact Old Testament Scripture (KJV loaded from offline Room database)
            Surface(
                color = Color(0xFF172033),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.30f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "OLD TESTAMENT SCRIPTURE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AntiqueGold
                    )
                    if (verses.isEmpty()) {
                        Text(
                            text = "Loading exact KJV Scripture from offline storage…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        verses.forEach { v ->
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            color = AntiqueGold,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    ) {
                                        append("${v.chapter}:${v.verse}  ")
                                    }
                                    append(v.text)
                                },
                                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFFF3EFE6)
                            )
                        }
                    }
                }
            }

            // How It Connects
            Surface(
                color = Color(0xFF141C2B),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.7.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "HOW IT CONNECTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = badgeColor
                    )
                    Text(
                        text = portal.connectionExplanation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE5E1D8)
                    )
                }
            }

            // Revelation Fulfillment
            Surface(
                color = Color(0xFF141C2B),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.7.dp, AntiqueGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "REVELATION FULFILLMENT • ${portal.revelationRef.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.9.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AntiqueGold
                    )
                    Text(
                        text = portal.revelationFulfillment,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE5E1D8)
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            Button(
                onClick = onReturnToScene,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AntiqueGold,
                    contentColor = Color(0xFF0C121E)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("prophecy_return_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Return to Scene", fontWeight = FontWeight.Bold)
            }
        }
    }
}
