package com.dgmltn.clipit.design

import androidx.compose.ui.graphics.Color

object ClipItColors {
    val Background = Color(0xFF121110)
    val Surface = Color(0xFF1C1A18)
    val SurfaceRaised = Color(0xFF262320)
    val Selected = Color(0xFF3D352D)
    val IconChip = Color(0xFF2E2A26)
    val Outline = Color(0xFF6B635A)
    val WaveformDim = Color(0xFF5A524A)
    val Text = Color(0xFFF2EEE8)
    val TextSecondary = Color(0xFFCFC8BD)
    val TextMuted = Color(0xFFA39C92)
    val Coral = Color(0xFFFF6B4A)
    val Destructive = Color(0xFFFF8A70)
    val OnPad = Color(0xFF1A1714)
    val Scrim = Color(0x9E121110)

    /** Pad colors by [com.dgmltn.clipit.domain.Clip.colorIndex]; also the color picker. */
    val Pads =
        listOf(
            Color(0xFFF2B8A0),
            Color(0xFFE8D08A),
            Color(0xFFA9D6A0),
            Color(0xFF8FCFD0),
            Color(0xFFA9B8EE),
            Color(0xFFD9A9E0),
        )

    val PadNames = listOf("Peach", "Sand", "Sage", "Teal", "Periwinkle", "Orchid")

    fun pad(colorIndex: Int): Color = Pads[colorIndex.mod(Pads.size)]
}
