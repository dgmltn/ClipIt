package com.dgmltn.clipit.board

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme

/** The dashed tile at the end of the board in edit mode: the only way to record a clip. */
@Composable
fun NewClipTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val outline = ClipItColors.Text.copy(alpha = 0.3f)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .height(PadHeight)
                .clip(PadShape)
                .drawBehind {
                    val stroke = 2.dp.toPx()
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(28.dp.toPx() - stroke / 2),
                        style =
                            Stroke(
                                width = stroke,
                                pathEffect =
                                    PathEffect.dashPathEffect(
                                        floatArrayOf(6.dp.toPx(), 4.dp.toPx())
                                    ),
                            ),
                    )
                }
                .clickable(
                    onClickLabel = "Record a new clip",
                    role = Role.Button,
                    onClick = onClick,
                ),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClipItIcon.Add(tint = ClipItColors.TextMuted)
        Text(
            "New clip",
            style = ClipItTheme.typography.labelStrong,
            color = ClipItColors.TextMuted,
        )
    }
}

@Preview
@Composable
private fun Preview_NewClipTile() {
    ClipItPreview { NewClipTile(onClick = {}, modifier = Modifier.width(173.dp)) }
}
