package com.dgmltn.clipit.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** The "Floating control" switch, shown while choosing a source and while recording. */
@Composable
fun FloatingControlRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ClipItColors.Surface)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
                .padding(start = 20.dp, top = 12.dp, end = 8.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                "Floating control",
                style = ClipItTheme.typography.buttonSmall,
                color = ClipItColors.Text,
            )
            Text(
                "Start and stop from any app",
                style = ClipItTheme.typography.caption,
                color = ClipItColors.TextMuted,
            )
        }
        Box(
            modifier = Modifier.size(width = 64.dp, height = 48.dp),
            contentAlignment = Alignment.Center,
        ) {
            SwitchTrack(checked)
        }
    }
}

@Composable
private fun SwitchTrack(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val track by animateColorAsState(if (checked) ClipItColors.Coral else ClipItColors.Outline)
    val thumbOffset by animateDpAsState(if (checked) 24.dp else 4.dp)
    Box(
        modifier = modifier.size(width = 52.dp, height = 32.dp).clip(CircleShape).background(track)
    ) {
        Box(
            modifier =
                Modifier.offset(x = thumbOffset, y = 4.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(ClipItColors.Background)
        )
    }
}

@Preview
@Composable
private fun Preview_FloatingControlRow_On() {
    ClipItPreview { FloatingControlRow(checked = true, onCheckedChange = {}) }
}

@Preview
@Composable
private fun Preview_FloatingControlRow_Off() {
    ClipItPreview { FloatingControlRow(checked = false, onCheckedChange = {}) }
}
