package com.dgmltn.clipit.recorder

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme

private val CardShape = RoundedCornerShape(24.dp)

/** One choice of what to record from. */
@Composable
fun SourceCard(
    icon: ClipItIcon,
    title: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(CardShape)
                .background(if (selected) ClipItColors.Selected else ClipItColors.Surface)
                .then(
                    if (selected) Modifier.border(2.dp, ClipItColors.Text, CardShape) else Modifier
                )
                .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
                .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(if (selected) ClipItColors.pad(0) else ClipItColors.IconChip),
            contentAlignment = Alignment.Center,
        ) {
            icon(tint = if (selected) ClipItColors.OnPad else ClipItColors.Text)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = ClipItTheme.typography.bodyStrong, color = ClipItColors.Text)
            Text(
                description,
                style = ClipItTheme.typography.label,
                color = if (selected) ClipItColors.TextSecondary else ClipItColors.TextMuted,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(ClipItColors.Text),
                contentAlignment = Alignment.Center,
            ) {
                ClipItIcon.Check(modifier = Modifier.size(16.dp), tint = ClipItColors.Background)
            }
        } else {
            Box(modifier = Modifier.size(24.dp).border(2.dp, ClipItColors.Outline, CircleShape))
        }
    }
}

@Preview
@Composable
private fun Preview_SourceCard_Selected() {
    ClipItPreview {
        SourceCard(
            icon = ClipItIcon.Speaker,
            title = "Device audio",
            description = "Whatever is playing in other apps",
            selected = true,
            onSelect = {},
        )
    }
}

@Preview
@Composable
private fun Preview_SourceCard_Unselected() {
    ClipItPreview {
        SourceCard(
            icon = ClipItIcon.Microphone,
            title = "Microphone",
            description = "Your voice or the room",
            selected = false,
            onSelect = {},
        )
    }
}
