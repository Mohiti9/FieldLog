package com.example.fieldlog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightScheme = lightColorScheme(
    primary = VisitSyncPalette.Forest,
    onPrimary = VisitSyncPalette.OnDark,
    primaryContainer = VisitSyncPalette.Mint,
    onPrimaryContainer = VisitSyncPalette.DeepForest,
    secondary = VisitSyncPalette.Blue,
    onSecondary = VisitSyncPalette.OnDark,
    secondaryContainer = VisitSyncPalette.BlueContainer,
    onSecondaryContainer = VisitSyncPalette.Ink,
    tertiary = VisitSyncPalette.Amber,
    onTertiary = VisitSyncPalette.OnDark,
    tertiaryContainer = VisitSyncPalette.AmberContainer,
    error = VisitSyncPalette.Danger,
    onError = VisitSyncPalette.OnDark,
    errorContainer = VisitSyncPalette.DangerContainer,
    onErrorContainer = VisitSyncPalette.Ink,
    background = VisitSyncPalette.Canvas,
    onBackground = VisitSyncPalette.Ink,
    surface = VisitSyncPalette.Card,
    onSurface = VisitSyncPalette.Ink,
    surfaceVariant = VisitSyncPalette.Mint,
    onSurfaceVariant = VisitSyncPalette.Slate,
    outline = VisitSyncPalette.Muted
)

private val DarkScheme = darkColorScheme(
    primary = VisitSyncPalette.MintDark,
    onPrimary = VisitSyncPalette.DeepForest,
    primaryContainer = VisitSyncPalette.DarkMint,
    onPrimaryContainer = VisitSyncPalette.MintDark,
    secondary = VisitSyncPalette.BlueContainer,
    onSecondary = VisitSyncPalette.Ink,
    secondaryContainer = VisitSyncPalette.Blue,
    onSecondaryContainer = VisitSyncPalette.BlueContainer,
    tertiary = VisitSyncPalette.AmberContainer,
    onTertiary = VisitSyncPalette.Ink,
    error = VisitSyncPalette.DangerContainer,
    onError = VisitSyncPalette.Ink,
    errorContainer = VisitSyncPalette.Danger,
    onErrorContainer = VisitSyncPalette.OnDark,
    background = VisitSyncPalette.DarkCanvas,
    onBackground = VisitSyncPalette.OnDark,
    surface = VisitSyncPalette.DarkCard,
    onSurface = VisitSyncPalette.OnDark,
    surfaceVariant = VisitSyncPalette.DarkMint,
    onSurfaceVariant = VisitSyncPalette.MintDark,
    outline = VisitSyncPalette.Muted
)

@Composable
fun FieldLogTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = { ProvideVisitSyncDimensions(content) }
    )
}
