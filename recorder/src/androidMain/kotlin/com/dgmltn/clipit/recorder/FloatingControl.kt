package com.dgmltn.clipit.recorder

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.domain.formatClock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The control drawn over other apps: a bubble that starts a clip, or, with [recording] set to the
 * take's length so far, a pill that stops it. Either can be dragged out of the way.
 */
@Composable
fun FloatingControl(
    recording: Duration?,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val draggable =
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDrag = { change, amount ->
                    change.consume()
                    currentOnDrag(amount)
                },
                onDragEnd = { currentOnDragEnd() },
            )
        }
    // The margin gives the shadow room inside the overlay window.
    Box(modifier = modifier.padding(8.dp)) {
        if (recording == null) {
            Box(
                modifier =
                    Modifier.shadow(8.dp, CircleShape)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ClipItColors.Surface)
                        .then(draggable)
                        .clickable(
                            onClickLabel = "Start recording",
                            role = Role.Button,
                            onClick = onStart,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(22.dp).clip(CircleShape).background(ClipItColors.Coral))
            }
        } else {
            Row(
                modifier =
                    Modifier.shadow(8.dp, CircleShape)
                        .height(56.dp)
                        .clip(CircleShape)
                        .background(ClipItColors.Surface)
                        .then(draggable)
                        .padding(start = 20.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(ClipItColors.Coral))
                Text(
                    recording.formatClock(),
                    modifier = Modifier.widthIn(min = 40.dp),
                    style = ClipItTheme.typography.pillTimer,
                    color = ClipItColors.Text,
                )
                Box(
                    modifier =
                        Modifier.size(44.dp)
                            .clip(CircleShape)
                            .background(ClipItColors.Coral)
                            .clickable(
                                onClickLabel = "Stop recording",
                                role = Role.Button,
                                onClick = onStop,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    ClipItIcon.Stop(
                        contentDescription = "Stop recording",
                        tint = ClipItColors.Background,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview_FloatingControl_Idle() {
    ClipItPreview {
        FloatingControl(recording = null, onStart = {}, onStop = {}, onDrag = {}, onDragEnd = {})
    }
}

@Preview
@Composable
private fun Preview_FloatingControl_Recording() {
    ClipItPreview {
        FloatingControl(recording = 7.seconds, onStart = {}, onStop = {}, onDrag = {}, onDragEnd = {})
    }
}
