package com.diksoochi.compass.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Brand palette
val ForestGreen = Color(0xFF123D32)
val WarmIvory = Color(0xFFF8F5EC)
val AntiqueGold = Color(0xFFC6A15B)
val DarkCharcoal = Color(0xFF202824)
val MutedSage = Color(0xFFA7B8A5)

// Shades of the brand palette
private val PaleGold = Color(0xFFE9D3A0)
private val DeepGold = Color(0xFF9E7A36)
private val NightGreen = Color(0xFF0E1714)
private val NightSurface = Color(0xFF182520)

internal val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WarmIvory,
    primaryContainer = Color(0xFFE3EADF),
    onPrimaryContainer = ForestGreen,
    secondary = Color(0xFF765617),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1E5CB),
    onSecondaryContainer = Color(0xFF3F2D08),
    background = WarmIvory,
    onBackground = DarkCharcoal,
    surface = WarmIvory,
    onSurface = DarkCharcoal,
    surfaceVariant = Color(0xFFECE8DA),
    onSurfaceVariant = Color(0xFF46534C),
    surfaceContainer = Color(0xFFFFFDF7),
    surfaceContainerHighest = Color(0xFFECE8DA),
    surfaceTint = ForestGreen,
    outline = Color(0xFF7C8B80),
    outlineVariant = Color(0xFFDAD6C6),
    error = Color(0xFF8F2F1B),
    onError = Color.White,
    errorContainer = Color(0xFFF9E3DA),
    onErrorContainer = Color(0xFF6E2110),
)

internal val DarkColors = darkColorScheme(
    primary = PaleGold,
    onPrimary = Color(0xFF2B2008),
    primaryContainer = Color(0xFF21372F),
    onPrimaryContainer = Color(0xFFE6EEE4),
    secondary = PaleGold,
    onSecondary = Color(0xFF2B2008),
    secondaryContainer = Color(0xFF3B3118),
    onSecondaryContainer = PaleGold,
    background = NightGreen,
    onBackground = Color(0xFFF3EFE2),
    surface = NightGreen,
    onSurface = Color(0xFFF3EFE2),
    surfaceVariant = Color(0xFF22302A),
    onSurfaceVariant = Color(0xFFBFCCC0),
    surfaceContainer = NightSurface,
    surfaceContainerHighest = Color(0xFF22302A),
    surfaceTint = PaleGold,
    outline = Color(0xFF87968B),
    outlineVariant = Color(0xFF31423A),
    error = Color(0xFFFFB4A0),
    onError = Color(0xFF5A1808),
    errorContainer = Color(0xFF4A2318),
    onErrorContainer = Color(0xFFFFDACF),
)

/** Colours of the instrument itself. The dial is deep green in both themes. */
@Immutable
data class DialColors(
    val faceCenter: Color,
    val faceEdge: Color,
    val bezel: Color,
    val ring: Color,
    val tick: Color,
    val label: Color,
    val number: Color,
    val north: Color,
    val needleLight: Color = PaleGold,
    val needleDark: Color = AntiqueGold,
    val needleEdge: Color = DeepGold,
    val tailLight: Color = Color(0xFFDDE4D8),
    val tailDark: Color = MutedSage,
    val hub: Color = WarmIvory,
    val hubText: Color = ForestGreen,
    val shadow: Color,
)

internal val LightDial = DialColors(
    faceCenter = Color(0xFF1A4D40),
    faceEdge = ForestGreen,
    bezel = Color(0xFF0C2D25),
    ring = AntiqueGold,
    tick = WarmIvory,
    label = WarmIvory,
    number = Color(0xFFC4D0C1),
    north = PaleGold,
    shadow = Color(0xFF0C2D25),
)

internal val DarkDial = LightDial.copy(
    faceCenter = Color(0xFF1C5144),
    bezel = Color(0xFF0A241D),
    shadow = Color.Black,
)

val LocalDialColors = staticCompositionLocalOf { LightDial }
