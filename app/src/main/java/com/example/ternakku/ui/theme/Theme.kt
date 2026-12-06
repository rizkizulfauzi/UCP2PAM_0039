package com.example.ternakku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = GreenContainer,
    onPrimaryContainer = GreenOnContainer,
    secondary = GreenSecondary,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = GreenContainer,
    onSecondaryContainer = GreenOnContainer,
    tertiary = EarthBrown,
    background = SurfaceApp,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = GreenContainer,
    onSurfaceVariant = TextSecondary,
    error = DangerRed,
    errorContainer = DangerContainer,
    outline = androidx.compose.ui.graphics.Color(0xFFBFCBB8)
)

private val DarkColorScheme = darkColorScheme(
    primary = GreenAccent,
    onPrimary = GreenPrimaryVariant,
    primaryContainer = GreenPrimaryVariant,
    onPrimaryContainer = GreenContainer,
    secondary = GreenAccent,
    tertiary = AmberWarn,
    background = androidx.compose.ui.graphics.Color(0xFF10160F),
    onBackground = androidx.compose.ui.graphics.Color(0xFFE6EFE2),
    surface = androidx.compose.ui.graphics.Color(0xFF161E15),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE6EFE2),
    error = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
)

@Composable
fun TernakKuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
