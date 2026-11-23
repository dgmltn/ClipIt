package com.dgmltn.clipit.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class PillButtonStyle(
    internal val container: Color,
    internal val content: Color,
    internal val height: Dp,
) {
    /** The screen's main action. */
    Primary(ClipItColors.Text, ClipItColors.Background, 56.dp),

    /** Starts a recording. Coral is for recording actions only. */
    Record(ClipItColors.Coral, ClipItColors.Background, 56.dp),
    Secondary(ClipItColors.Surface, ClipItColors.Text, 48.dp),
}
