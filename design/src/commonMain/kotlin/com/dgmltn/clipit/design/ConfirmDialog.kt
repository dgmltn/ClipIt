package com.dgmltn.clipit.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.window.Dialog

/**
 * Asks before going ahead. [confirm] is drawn in the destructive color unless [destructive] is
 * turned off.
 */
@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    dismiss: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    destructive: Boolean = true,
) {
    Dialog(onDismissRequest = onDismiss) {
        ConfirmDialogContent(
            title = title,
            body = body,
            dismiss = dismiss,
            confirm = confirm,
            onDismiss = onDismiss,
            onConfirm = onConfirm,
            destructive = destructive,
        )
    }
}

@Composable
fun ConfirmDialogContent(
    title: String,
    body: String,
    dismiss: String,
    confirm: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = true,
) {
    Column(
        modifier =
            modifier
                .width(312.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(ClipItColors.SurfaceRaised)
                .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(title, style = ClipItTheme.typography.dialogTitle, color = ClipItColors.Text)
        Text(body, style = ClipItTheme.typography.body, color = ClipItColors.TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            DialogAction(dismiss, ClipItColors.Text, onDismiss)
            DialogAction(
                confirm,
                if (destructive) ClipItColors.Destructive else ClipItColors.Coral,
                onConfirm,
            )
        }
    }
}

@Composable
private fun DialogAction(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .height(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = ClipItTheme.typography.buttonSmall, color = color)
    }
}

@Preview
@Composable
private fun Preview_ConfirmDialogContent() {
    ClipItPreview {
        ConfirmDialogContent(
            title = "Discard this clip?",
            body = "The recording will be deleted and can't be recovered.",
            dismiss = "Keep editing",
            confirm = "Discard",
            onDismiss = {},
            onConfirm = {},
        )
    }
}
