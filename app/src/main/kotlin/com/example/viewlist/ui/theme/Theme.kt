package com.example.viewlist.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = AccentPrimary,
    onPrimary = Color(0xFF0D0020),
    primaryContainer = Color(0xFF2D1B4A),
    onPrimaryContainer = AccentPrimary,
    secondary = AccentIndigo,
    onSecondary = Color(0xFF0A0820),
    secondaryContainer = Color(0xFF2A2456),
    onSecondaryContainer = TextPrimary,
    tertiary = Saffron,
    onTertiary = Color(0xFF2A1600),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = CardBg,
    onSurfaceVariant = TextSecondary,
    // Menus, dialogs, date picker and snackbars read these — without them they fall back
    // to Material's grey defaults, which clash with the night-sky palette.
    surfaceContainerLowest = Background,
    surfaceContainerLow = Color(0xFF141228),
    surfaceContainer = Surface,
    surfaceContainerHigh = CardBg,
    surfaceContainerHighest = CardElevated,
    surfaceBright = CardElevated,
    surfaceDim = Background,
    inverseSurface = Color(0xFF3A2E5C),
    inverseOnSurface = TextPrimary,
    inversePrimary = SakuraPetal,
    outline = BorderColor,
    outlineVariant = Color(0xFF2E2A50),
    error = DeleteRed,
)

@Composable
fun ViewListTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = Typography,
        content = content,
    )
}
