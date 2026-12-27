package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.VisualStyle

data class PatmosVisualConfig(
    val style: VisualStyle = VisualStyle.CLASSICAL_SACRED,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val animationsEnabled: Boolean = true,
    val fontScale: Float = 1f,
    val ambientVisualsEnabled: Boolean = true
)

val LocalPatmosVisualConfig = staticCompositionLocalOf { PatmosVisualConfig() }

private val HighContrastScheme = darkColorScheme(
    primary = Color(0xFFFFD86B),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF473500),
    onPrimaryContainer = Color(0xFFFFEEB8),
    secondary = Color(0xFF7BE8DF),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF003B38),
    onSecondaryContainer = Color(0xFFCFFAF6),
    tertiary = Color(0xFFFFFFFF),
    onTertiary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF0A0A0C),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF1A1A20),
    onSurfaceVariant = Color(0xFFF0F0F5),
    outline = Color(0xFFBDBDC7),
    error = Color(0xFFFF7A85),
    onError = Color(0xFF000000)
)

private fun colorSchemeForStyle(style: VisualStyle): ColorScheme = when (style) {
    VisualStyle.CINEMATIC_EPIC -> darkColorScheme(
        primary = AntiqueGold,
        onPrimary = Color(0xFF1A1204),
        primaryContainer = Color(0xFF3E2D12),
        onPrimaryContainer = RadiantGold,
        secondary = CelestialAzure,
        onSecondary = Color(0xFF071322),
        secondaryContainer = Color(0xFF18314D),
        onSecondaryContainer = RadiantSilver,
        tertiary = LivingTurquoise,
        background = MidnightVoid,
        onBackground = WarmWhite,
        surface = MidnightDeep,
        onSurface = WarmWhite,
        surfaceVariant = MidnightSurfaceHigh,
        onSurfaceVariant = SilverMist,
        outline = MidnightOutline,
        error = SacredCrimson,
        onError = WarmWhite
    )
    VisualStyle.CLASSICAL_SACRED -> darkColorScheme(
        primary = Color(0xFFE8BE68),
        onPrimary = Color(0xFF1D1303),
        primaryContainer = Color(0xFF3D2A13),
        onPrimaryContainer = Color(0xFFFCE8B8),
        secondary = Color(0xFF69B8B0),
        onSecondary = Color(0xFF04201E),
        secondaryContainer = Color(0xFF183937),
        onSecondaryContainer = Color(0xFFC4ECE8),
        tertiary = Color(0xFFD69F6C),
        background = Color(0xFF0A0E17),
        onBackground = WarmWhite,
        surface = Color(0xFF121825),
        onSurface = WarmWhite,
        surfaceVariant = Color(0xFF1D2638),
        onSurfaceVariant = ParchmentWhite,
        outline = Color(0xFF3A445A),
        error = SacredCrimson,
        onError = WarmWhite
    )
    VisualStyle.SYMBOLIC_SURREALISM -> darkColorScheme(
        primary = Color(0xFFE7C875),
        onPrimary = Color(0xFF1A1405),
        primaryContainer = Color(0xFF3B2E1E),
        onPrimaryContainer = Color(0xFFFBF0CC),
        secondary = SoftViolet,
        onSecondary = Color(0xFF18102B),
        secondaryContainer = Color(0xFF302452),
        onSecondaryContainer = Color(0xFFE6DCF7),
        tertiary = LivingTurquoise,
        background = Color(0xFF0B0A18),
        onBackground = WarmWhite,
        surface = Color(0xFF141226),
        onSurface = WarmWhite,
        surfaceVariant = Color(0xFF211E3A),
        onSurfaceVariant = Color(0xFFD5D2EA),
        outline = Color(0xFF423C68),
        error = SacredCrimson,
        onError = WarmWhite
    )
    VisualStyle.DARK_MANUSCRIPT -> darkColorScheme(
        primary = Color(0xFFF0C969),
        onPrimary = Color(0xFF161004),
        primaryContainer = Color(0xFF382A0E),
        onPrimaryContainer = Color(0xFFFFEDC2),
        secondary = RadiantSilver,
        onSecondary = Color(0xFF13161B),
        secondaryContainer = Color(0xFF292E38),
        onSecondaryContainer = Color(0xFFF0F4FA),
        tertiary = SacredCrimson,
        background = CharcoalDeep,
        onBackground = ParchmentWhite,
        surface = CharcoalSurface,
        onSurface = ParchmentWhite,
        surfaceVariant = CharcoalSurfaceHigh,
        onSurfaceVariant = Color(0xFFC8C2B4),
        outline = Color(0xFF494338),
        error = Color(0xFFD1525D),
        onError = WarmWhite
    )
    VisualStyle.HISTORICAL_REALISM -> darkColorScheme(
        primary = Color(0xFFD6A868),
        onPrimary = Color(0xFF1D1306),
        primaryContainer = Color(0xFF3E2D1A),
        onPrimaryContainer = Color(0xFFF7E2C1),
        secondary = Color(0xFF6B9BB5),
        onSecondary = Color(0xFF0B1C26),
        secondaryContainer = Color(0xFF1D3542),
        onSecondaryContainer = Color(0xFFD3E7F2),
        tertiary = Color(0xFF8AA88E),
        background = Color(0xFF101317),
        onBackground = ParchmentWhite,
        surface = Color(0xFF171C22),
        onSurface = ParchmentWhite,
        surfaceVariant = Color(0xFF232B33),
        onSurfaceVariant = Color(0xFFC5C9CE),
        outline = Color(0xFF3F4852),
        error = Color(0xFFC5544E),
        onError = WarmWhite
    )
    VisualStyle.ETHEREAL_HEAVENLY -> darkColorScheme(
        primary = Color(0xFFF5DE9A),
        onPrimary = Color(0xFF1B1505),
        primaryContainer = Color(0xFF2A445C),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFF6BE0D6),
        onSecondary = Color(0xFF052422),
        secondaryContainer = Color(0xFF14424A),
        onSecondaryContainer = Color(0xFFD6FAF7),
        tertiary = Color(0xFF85B8F2),
        background = Color(0xFF0B192B),
        onBackground = Color(0xFFF8FAFF),
        surface = Color(0xFF11243C),
        onSurface = Color(0xFFF8FAFF),
        surfaceVariant = Color(0xFF1C3554),
        onSurfaceVariant = Color(0xFFD3E2F4),
        outline = Color(0xFF3C5E85),
        error = Color(0xFFE06E78),
        onError = Color(0xFF21070A)
    )
    VisualStyle.WATERCOLOR_PROPHETIC -> darkColorScheme(
        primary = Color(0xFFDFBE7D),
        onPrimary = Color(0xFF1E1608),
        primaryContainer = Color(0xFF3D3431),
        onPrimaryContainer = Color(0xFFFAF0DC),
        secondary = Color(0xFF7CBFC0),
        onSecondary = Color(0xFF0C2122),
        secondaryContainer = Color(0xFF213C40),
        onSecondaryContainer = Color(0xFFD7F0F0),
        tertiary = Color(0xFFB59EC9),
        background = Color(0xFF131621),
        onBackground = Color(0xFFF6F1E7),
        surface = Color(0xFF1C2130),
        onSurface = Color(0xFFF6F1E7),
        surfaceVariant = Color(0xFF282F42),
        onSurfaceVariant = Color(0xFFD2CEC7),
        outline = Color(0xFF474E63),
        error = Color(0xFFC96868),
        onError = WarmWhite
    )
    VisualStyle.ANCIENT_MIDDLE_EASTERN -> darkColorScheme(
        primary = Color(0xFFE0AA5A),
        onPrimary = Color(0xFF211303),
        primaryContainer = Color(0xFF4A3117),
        onPrimaryContainer = Color(0xFFFBE4BC),
        secondary = Color(0xFF5CA39C),
        onSecondary = Color(0xFF06211F),
        secondaryContainer = Color(0xFF1B3B38),
        onSecondaryContainer = Color(0xFFC9EAE6),
        tertiary = Color(0xFFC7734B),
        background = Color(0xFF130E0C),
        onBackground = Color(0xFFF5EBD8),
        surface = Color(0xFF1D1613),
        onSurface = Color(0xFFF5EBD8),
        surfaceVariant = Color(0xFF2B221D),
        onSurfaceVariant = Color(0xFFD4C5AD),
        outline = Color(0xFF524034),
        error = Color(0xFFCC4B4B),
        onError = WarmWhite
    )
}

private val PatmosShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PatmosVisionTheme(
    visualConfig: PatmosVisualConfig = PatmosVisualConfig(),
    content: @Composable () -> Unit
) {
    val scheme = if (visualConfig.highContrast) {
        HighContrastScheme
    } else {
        colorSchemeForStyle(visualConfig.style)
    }
    val typography = buildPatmosTypography(
        fontScale = visualConfig.fontScale,
        scriptureSerif = true
    )

    CompositionLocalProvider(LocalPatmosVisualConfig provides visualConfig) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = PatmosShapes,
            content = content
        )
    }
}
