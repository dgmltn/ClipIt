package com.dgmltn.clipit.board

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme

/** What can be done with one pad in edit mode. */
@Composable
fun PadActionsSheet(
    name: String,
    length: String,
    colorIndex: Int,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(ClipItColors.SurfaceRaised)
                // Swallows taps so they do not fall through to the scrim and close the sheet.
                .clickable(enabled = false, onClick = {})
                .navigationBarsPadding()
                .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp)
    ) {
        Box(
            modifier =
                Modifier.align(Alignment.CenterHorizontally)
                    .size(width = 32.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(ClipItColors.Outline)
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier.size(40.dp).clip(CircleShape).background(ClipItColors.pad(colorIndex))
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, style = ClipItTheme.typography.padName, color = ClipItColors.Text)
                Text(length, style = ClipItTheme.typography.caption, color = ClipItColors.TextMuted)
            }
        }
        ActionRow(ClipItIcon.Trim, "Edit clip", ClipItColors.Text, onEdit)
        ActionRow(ClipItIcon.Duplicate, "Duplicate", ClipItColors.Text, onDuplicate)
        ActionRow(ClipItIcon.Delete, "Delete", ClipItColors.Destructive, onDelete)
    }
}

@Composable
private fun ActionRow(
    icon: ClipItIcon,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon(tint = color)
        Text(label, style = ClipItTheme.typography.rowTitle, color = color)
    }
}

@Preview
@Composable
private fun Preview_PadActionsSheet() {
    ClipItPreview(padding = 0.dp) {
        PadActionsSheet(
            name = "Airhorn",
            length = "0:03",
            colorIndex = 0,
            onEdit = {},
            onDuplicate = {},
            onDelete = {},
        )
    }
}
