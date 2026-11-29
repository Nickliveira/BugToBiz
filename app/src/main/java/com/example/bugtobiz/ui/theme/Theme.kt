package com.example.bugtobiz.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Green,
    onPrimary = Surface,
    primaryContainer = Mint,
    onPrimaryContainer = GreenDark,
    secondaryContainer = Mint,
    onSecondaryContainer = GreenDark,
    background = Background,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    onSurfaceVariant = Muted,
    outlineVariant = Border,
    tertiaryContainer = AmberBackground,
    onTertiaryContainer = AmberText,
    error = ErrorRed,
)

private val DarkColors = darkColorScheme(
    primary = GreenLight,
    onPrimary = GreenDark,
    primaryContainer = GreenContainerDark,
    onPrimaryContainer = Mint,
    secondaryContainer = GreenContainerDark,
    onSecondaryContainer = Mint,
    background = BackgroundDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    onSurfaceVariant = MutedDark,
    outlineVariant = BorderDark,
    tertiaryContainer = AmberBackgroundDark,
    onTertiaryContainer = AmberTextDark,
    error = ErrorRedDark,
)

@Composable
fun BugToBizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
