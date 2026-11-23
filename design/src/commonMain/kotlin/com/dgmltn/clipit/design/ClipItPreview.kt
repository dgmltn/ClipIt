package com.dgmltn.clipit.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The base of every preview: the theme on the app's real background. */
@Suppress("ModifierMissing")
@Composable
fun ClipItPreview(
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    ClipItTheme { Surface { Box(modifier = Modifier.padding(padding), content = content) } }
}
