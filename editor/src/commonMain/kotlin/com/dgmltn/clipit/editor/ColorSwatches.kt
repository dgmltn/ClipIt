package com.dgmltn.clipit.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItPreview

/** The six pad colors. The chosen one wears a ring. */
@Composable
fun ColorSwatches(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp).selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ClipItColors.Pads.forEachIndexed { index, color ->
            Box(
                modifier =
                    Modifier.size(44.dp)
                        .drawBehind {
                            if (index == selected) {
                                drawCircle(
                                    ClipItColors.Text,
                                    radius = size.minDimension / 2 + 5.dp.toPx(),
                                )
                                drawCircle(
                                    ClipItColors.Background,
                                    radius = size.minDimension / 2 + 3.dp.toPx(),
                                )
                            }
                            drawCircle(color)
                        }
                        .clip(CircleShape)
                        .selectable(
                            selected = index == selected,
                            role = Role.RadioButton,
                            onClick = { onSelect(index) },
                        )
                        .semantics { contentDescription = ClipItColors.PadNames[index] }
            )
        }
    }
}

@Preview
@Composable
private fun Preview_ColorSwatches() {
    ClipItPreview { ColorSwatches(selected = 2, onSelect = {}) }
}
