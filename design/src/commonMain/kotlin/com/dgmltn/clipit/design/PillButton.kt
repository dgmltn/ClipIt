package com.dgmltn.clipit.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** A fully rounded button. [leading] sits in front of the label. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: PillButtonStyle = PillButtonStyle.Primary,
    textStyle: TextStyle = ClipItTheme.typography.bodyStrong,
    leading: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .height(style.height)
                .clip(CircleShape)
                .background(style.container)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke(this)
        Text(text = text, style = textStyle, color = style.content, maxLines = 1)
    }
}

@Preview
@Composable
private fun Preview_PillButton_Styles() {
    ClipItPreview {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PillButtonStyle.entries.forEach { style ->
                PillButton(
                    text = style.name,
                    onClick = {},
                    modifier = Modifier.fillMaxWidth(),
                    style = style,
                )
            }
        }
    }
}
