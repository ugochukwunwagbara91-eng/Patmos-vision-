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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.VisualStyle
import com.example.ui.PatmosViewModel
import com.example.ui.theme.ScenePalettes

@Composable
fun VisualBibleScreen(
    viewModel: PatmosViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Column {
                Text("VISUAL BIBLE", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                Text("Consistent sacred art direction across all scenes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("GLOBAL VISUAL STYLES (tap to apply)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            items(VisualStyle.entries) { style ->
                val active = prefs.globalVisualStyle == style
                Surface(
                    onClick = { viewModel.setVisualStyle(style) },
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(if (active) 1.5.dp else 0.8.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(style.displayName + if (active) "  (Active)" else "", style = MaterialTheme.typography.titleSmall, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        Text(style.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text("ENVIRONMENT PALETTES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            items(ScenePalettes.all) { p ->
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Brush.verticalGradient(listOf(p.skyTop, p.skyMid, p.horizon, p.accent)), RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(p.label, style = MaterialTheme.typography.titleSmall)
                            Text("Key: ${p.key} • Used in procedural & blended artwork", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                VisualRuleCard(
                    "Characters & Prophets",
                    "• John: Aged apostle in simple Aegean wool cloak, silhouetted reverently without theatrical exaggeration.\n• Isaiah: Jerusalem temple sanctuary, linen vestments, soft rising incense.\n• Ezekiel: River Chebar shore, indigo sky, sapphire brightness.\n• Daniel: Babylon twilight rooftops, scrolls, white-gold heavenly courtroom.\n• Zechariah: Night watch olive trees and brass lampstand."
                )
            }
            item {
                VisualRuleCard(
                    "Recurring Symbols Lexicon",
                    "• Seven Lampstands = The seven churches illuminated by the Spirit.\n• Emerald Rainbow = Covenant mercy surrounding the throne.\n• Sealed Scroll = History locked until redeemed by the Lamb.\n• Sea of Glass = Restless chaos calmed into crystal stillness.\n• River & Tree of Life = Restoration of Eden across the New Jerusalem."
                )
            }
            item {
                VisualRuleCard(
                    "Lighting, Typography & Motion Rules",
                    "• Typography: Cinzel (display headers), Cormorant Garamond (Scripture reading), Plus Jakarta Sans (controls & notes).\n• Lighting: Directional divine shafts, warm antique gold accents, dark lower vignettes guaranteeing WCAG contrast.\n• Motion: Gentle slow drift, calm particle rise, zero harsh flashing; fully disabled when Reduce Motion is enabled."
                )
            }
        }
    }
}

@Composable
private fun VisualRuleCard(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
