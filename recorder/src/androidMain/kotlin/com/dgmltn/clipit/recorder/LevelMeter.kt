package com.dgmltn.clipit.recorder

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.domain.LiveLevelCount
import com.dgmltn.clipit.domain.displayLevel
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/** The last few seconds of input level, newest on the right and fading towards the left. */
@Composable
fun LevelMeter(
    levels: ImmutableList<Float>,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier =
            modifier.fillMaxWidth().padding(horizontal = 8.dp).semantics {
                contentDescription = "Live audio level"
            }
    ) {
        val gap = 3.dp.toPx()
        val barWidth = (size.width - gap * (LiveLevelCount - 1)) / LiveLevelCount
        val radius = CornerRadius(2.dp.toPx())
        val empty = LiveLevelCount - levels.size
        for (slot in 0 until LiveLevelCount) {
            val level = levels.getOrNull(slot - empty) ?: 0f
            val height = size.height * (0.04f + 0.88f * displayLevel(level))
            drawRoundRect(
                color = ClipItColors.Coral,
                topLeft = Offset(slot * (barWidth + gap), (size.height - height) / 2),
                size = Size(barWidth, height),
                cornerRadius = radius,
                alpha = 0.28f + 0.72f * slot / (LiveLevelCount - 1),
            )
        }
    }
}

@Preview
@Composable
private fun Preview_LevelMeter_Full() {
    ClipItPreview {
        LevelMeter(
            List(LiveLevelCount) { abs(sin(it * 0.55f + 1)) * 0.8f }.toImmutableList(),
            modifier = Modifier.height(160.dp),
        )
    }
}

@Preview
@Composable
private fun Preview_LevelMeter_JustStarted() {
    ClipItPreview {
        LevelMeter(persistentListOf(0.2f, 0.6f, 0.4f), modifier = Modifier.height(160.dp))
    }
}
