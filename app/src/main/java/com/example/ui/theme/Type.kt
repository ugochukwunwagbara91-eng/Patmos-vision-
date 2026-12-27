package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CinzelFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Medium),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val CormorantFamily = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.Medium),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond, FontWeight.Bold)
)

val PlusJakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun buildPatmosTypography(fontScale: Float = 1f, scriptureSerif: Boolean = true): Typography {
    val s = fontScale.coerceIn(0.85f, 1.45f)
    val readingFamily = if (scriptureSerif) CormorantFamily else PlusJakartaFamily
    return Typography(
        displayLarge = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (36 * s).sp,
            lineHeight = (44 * s).sp,
            letterSpacing = 1.4.sp
        ),
        displayMedium = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (28 * s).sp,
            lineHeight = (35 * s).sp,
            letterSpacing = 1.0.sp
        ),
        headlineLarge = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (24 * s).sp,
            lineHeight = (30 * s).sp,
            letterSpacing = 0.8.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (20 * s).sp,
            lineHeight = (26 * s).sp,
            letterSpacing = 0.6.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (18 * s).sp,
            lineHeight = (24 * s).sp,
            letterSpacing = 0.4.sp
        ),
        titleLarge = TextStyle(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18 * s).sp,
            lineHeight = (24 * s).sp,
            letterSpacing = 0.5.sp
        ),
        titleMedium = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (15 * s).sp,
            lineHeight = (21 * s).sp,
            letterSpacing = 0.15.sp
        ),
        titleSmall = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * s).sp,
            lineHeight = (18 * s).sp,
            letterSpacing = 0.2.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = readingFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (19 * s).sp,
            lineHeight = (28 * s).sp,
            letterSpacing = 0.2.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14 * s).sp,
            lineHeight = (20 * s).sp,
            letterSpacing = 0.15.sp
        ),
        bodySmall = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12 * s).sp,
            lineHeight = (17 * s).sp,
            letterSpacing = 0.2.sp
        ),
        labelLarge = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13 * s).sp,
            lineHeight = (18 * s).sp,
            letterSpacing = 0.6.sp
        ),
        labelMedium = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11 * s).sp,
            lineHeight = (15 * s).sp,
            letterSpacing = 0.5.sp
        ),
        labelSmall = TextStyle(
            fontFamily = PlusJakartaFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10 * s).sp,
            lineHeight = (13 * s).sp,
            letterSpacing = 0.6.sp
        )
    )
}
