package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = FriendlyBluePrimary,
    onPrimary = FriendlyOnPrimary,
    primaryContainer = DarkSlateSurfaceVariant,
    onPrimaryContainer = SoftCreamText,
    secondary = MintSecondary,
    onSecondary = MintOnSecondary,
    secondaryContainer = MintOnSecondaryContainer,
    onSecondaryContainer = MintSecondaryContainer,
    tertiary = WarmAmberTertiary,
    background = DarkSlateBackground,
    onBackground = SoftCreamText,
    surface = DarkSlateSurface,
    onSurface = SoftCreamText,
    surfaceVariant = DarkSlateSurfaceVariant,
    onSurfaceVariant = SoftSlateMuted
)

private val LightColorScheme = lightColorScheme(
    primary = FriendlyBluePrimary,
    onPrimary = FriendlyOnPrimary,
    primaryContainer = FriendlyPrimaryContainer,
    onPrimaryContainer = FriendlyOnPrimaryContainer,
    secondary = MintSecondary,
    onSecondary = MintOnSecondary,
    secondaryContainer = MintSecondaryContainer,
    onSecondaryContainer = MintOnSecondaryContainer,
    tertiary = WarmAmberTertiary,
    tertiaryContainer = WarmAmberContainer,
    background = CreamBackground,
    onBackground = DarkEspressoText,
    surface = CreamSurface,
    onSurface = DarkEspressoText,
    surfaceVariant = SoftSkySurfaceVariant,
    onSurfaceVariant = MutedSlateText
)

@Composable
fun NoahPerdonameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
