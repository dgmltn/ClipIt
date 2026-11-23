package com.dgmltn.clipit.design

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val ColorScheme =
    darkColorScheme(
        primary = ClipItColors.Text,
        onPrimary = ClipItColors.Background,
        background = ClipItColors.Background,
        onBackground = ClipItColors.Text,
        surface = ClipItColors.Background,
        onSurface = ClipItColors.Text,
        onSurfaceVariant = ClipItColors.TextMuted,
        surfaceContainer = ClipItColors.Surface,
        surfaceContainerHigh = ClipItColors.SurfaceRaised,
        surfaceContainerLow = ClipItColors.SurfaceRaised,
        error = ClipItColors.Destructive,
        scrim = ClipItColors.Scrim,
    )

/** Dark only: the app has no light theme. */
@Composable
fun ClipItTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalClipItTypography provides clipItTypography()) {
        MaterialTheme(colorScheme = ColorScheme, content = content)
    }
}

object ClipItTheme {
    val typography: ClipItTypography
        @Composable @ReadOnlyComposable get() = LocalClipItTypography.current
}
