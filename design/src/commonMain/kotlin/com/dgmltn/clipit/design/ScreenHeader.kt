package com.dgmltn.clipit.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The height of every screen's top bar, not counting the status bar above it. */
val TopBarHeight: Dp = 64.dp

/**
 * The bar across the top of every screen: the title, with [navigation] in front of it and [action]
 * at the far end. It is see-through enough for content scrolling beneath it to show, and it covers
 * the status bar, so place it at the very top of the screen.
 */
@Composable
fun ClipItTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(ClipItColors.Background.copy(alpha = 0.8f))
                .statusBarsPadding()
                .height(TopBarHeight)
                .padding(start = if (navigation == null) 24.dp else 12.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigation != null) {
            navigation()
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = ClipItTheme.typography.display,
            color = ClipItColors.Text,
            maxLines = 1,
        )
        action?.invoke()
    }
}

/** A top bar whose leading icon leaves the screen. */
@Composable
fun ScreenHeader(
    title: String,
    navigationIcon: ClipItIcon,
    navigationLabel: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ClipItTopBar(
        title = title,
        modifier = modifier,
        navigation = {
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
        },
    )
}

@Preview
@Composable
private fun Preview_ClipItTopBar_TitleOnly() {
    ClipItPreview(padding = 0.dp) { ClipItTopBar("ClipIt") }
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
