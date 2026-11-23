package com.dgmltn.clipit.design

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** A screen's title, with the icon that leaves the screen in front of it. */
@Composable
fun ScreenHeader(
    title: String,
    navigationIcon: ClipItIcon,
    navigationLabel: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 12.dp, top = 28.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier.size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        onClickLabel = navigationLabel,
                        role = Role.Button,
                        onClick = onNavigate,
                    ),
            contentAlignment = Alignment.Center,
        ) {
            navigationIcon(contentDescription = navigationLabel, tint = ClipItColors.Text)
        }
        Spacer(Modifier.width(4.dp))
        ScreenTitle(title)
    }
}

@Composable
fun ScreenTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        modifier = modifier.semantics { heading() },
        style = ClipItTheme.typography.title,
        color = ClipItColors.Text,
        maxLines = 1,
    )
}

@Preview
@Composable
private fun Preview_ScreenHeader_Back() {
    ClipItPreview(padding = 0.dp) {
        ScreenHeader("New clip", ClipItIcon.Back, "Back to board", onNavigate = {})
    }
}

@Preview
@Composable
private fun Preview_ScreenHeader_Close() {
    ClipItPreview(padding = 0.dp) {
        ScreenHeader("Edit clip", ClipItIcon.Close, "Discard clip", onNavigate = {})
    }
}
