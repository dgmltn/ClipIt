package com.dgmltn.clipit.board

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.domain.Playback
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal val PadShape = RoundedCornerShape(28.dp)
internal val PadHeight = 150.dp

/** One clip on the board. [highlighted] draws the ring a playing or selected pad wears. */
@Composable
fun Pad(
    name: String,
    length: String,
    colorIndex: Int,
    playback: Playback?,
    editing: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playing = playback != null
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(PadHeight)
                .clip(PadShape)
                .background(ClipItColors.pad(colorIndex))
                .then(
                    if (highlighted) Modifier.border(3.dp, ClipItColors.OnPad, PadShape)
                    else Modifier
                )
                .clickable(
                    onClickLabel = if (editing) "Edit $name" else "Play $name",
                    role = Role.Button,
                    onClick = onClick,
                )
    ) {
        Column(
            modifier = Modifier.matchParentSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconChip(if (playing) ClipItIcon.Pause else ClipItIcon.Play)
                if (editing) EditBadge()
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = name,
                    style = ClipItTheme.typography.padName,
                    color = ClipItColors.OnPad,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = length,
                    style = ClipItTheme.typography.captionStrong,
                    color = ClipItColors.OnPad.copy(alpha = 0.72f),
                )
            }
        }
        if (playback != null) {
            PlaybackBar(playback, modifier = Modifier.align(Alignment.BottomStart))
        }
    }
}

@Composable
private fun IconChip(
    icon: ClipItIcon,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ClipItColors.OnPad.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        icon(tint = ClipItColors.OnPad)
    }
}

@Composable
private fun EditBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(32.dp).clip(CircleShape).background(ClipItColors.OnPad),
        contentAlignment = Alignment.Center,
    ) {
        ClipItIcon.Edit(modifier = Modifier.size(16.dp), tint = ClipItColors.Text)
    }
}

/** Grows along the pad's bottom edge as the sound plays. */
@Composable
private fun PlaybackBar(
    playback: Playback,
    modifier: Modifier = Modifier,
) {
    var progress by remember(playback) { mutableFloatStateOf(playback.progress()) }
    LaunchedEffect(playback) {
        while (progress < 1f) withFrameNanos { progress = playback.progress() }
    }
    val color = ClipItColors.OnPad.copy(alpha = 0.35f)
    Box(
        modifier =
            modifier.fillMaxWidth().height(6.dp).drawBehind {
                drawRect(color, size = Size(size.width * progress, size.height))
            }
    )
}

@Preview
@Composable
private fun Preview_Pad_Idle() {
    ClipItPreview {
        Pad(
            name = "Airhorn",
            length = "0:03",
            colorIndex = 0,
            playback = null,
            editing = false,
            highlighted = false,
            onClick = {},
            modifier = Modifier.width(173.dp),
        )
    }
}

@Preview
@Composable
private fun Preview_Pad_Playing() {
    ClipItPreview {
        Pad(
            name = "Applause",
            length = "0:05",
            colorIndex = 2,
            playback = Playback(TimeSource.Monotonic.markNow() - 3.seconds, 5.seconds),
            editing = false,
            highlighted = true,
            onClick = {},
            modifier = Modifier.width(173.dp),
        )
    }
}

@Preview
@Composable
private fun Preview_Pad_Editing() {
    ClipItPreview {
        Pad(
            name = "A clip with quite a long name",
            length = "0:02",
            colorIndex = 4,
            playback = null,
            editing = true,
            highlighted = false,
            onClick = {},
            modifier = Modifier.width(173.dp),
        )
    }
}
