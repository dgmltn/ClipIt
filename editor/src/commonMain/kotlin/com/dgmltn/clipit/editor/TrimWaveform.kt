package com.dgmltn.clipit.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.displayLevel
import com.dgmltn.clipit.domain.formatSecondsTenths
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

private val HandleWidth = 14.dp
private val HandleInset = 20.dp

/**
 * The clip's waveform with a draggable handle at each end of the trim. The part that will play is
 * bright, the rest dimmed, and [playback] moves a playhead across it.
 */
@Composable
fun TrimWaveform(
    peaks: ImmutableList<Float>,
    duration: Duration,
    trim: TrimRange,
    accent: Color,
    playback: Playback?,
    onTrimStartChange: (Duration) -> Unit,
    onTrimEndChange: (Duration) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentTrim by rememberUpdatedState(trim)
    val currentOnStart by rememberUpdatedState(onTrimStartChange)
    val currentOnEnd by rememberUpdatedState(onTrimEndChange)
    var playhead by remember { mutableFloatStateOf(-1f) }
    LaunchedEffect(playback, trim, duration) {
        playhead = -1f
        if (playback == null || duration <= Duration.ZERO) return@LaunchedEffect
        while (true) {
            withFrameNanos {
                playhead =
                    ((trim.start + trim.length * playback.progress().toDouble()) / duration)
                        .toFloat()
            }
        }
    }
    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(ClipItColors.Surface)
                // The handles sit where Android's back gesture begins. The gesture starts in the
                // margin beside the card, so the band it is switched off in runs edge to edge.
                .systemGestureExclusion { coordinates ->
                    val left = coordinates.positionInRoot().x
                    val screenWidth = coordinates.findRootCoordinates().size.width
                    Rect(-left, 0f, screenWidth - left, coordinates.size.height.toFloat())
                }
                .semantics {
                    contentDescription =
                        "Waveform, trimmed from ${trim.start.formatSecondsTenths()} to ${trim.end.formatSecondsTenths()}"
                }
                .pointerInput(duration) {
                    if (duration <= Duration.ZERO) return@pointerInput
                    val inset = HandleWidth.toPx()
                    fun fractionAt(x: Float): Float =
                        ((x - inset) / (size.width - 2 * inset)).coerceIn(0f, 1f)
                    var draggingStart = true
                    detectHorizontalDragGestures(
                        onDragStart = { down ->
                            val at = fractionAt(down.x)
                            val start = (currentTrim.start / duration).toFloat()
                            val end = (currentTrim.end / duration).toFloat()
                            draggingStart = abs(at - start) <= abs(at - end)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val position = duration * fractionAt(change.position.x).toDouble()
                            if (draggingStart) currentOnStart(position) else currentOnEnd(position)
                        },
                    )
                }
    ) {
        if (duration <= Duration.ZERO) return@Canvas
        val inset = HandleWidth.toPx()
        val span = size.width - 2 * inset
        val startX = inset + span * (trim.start / duration).toFloat()
        val endX = inset + span * (trim.end / duration).toFloat()
        drawBars(peaks, inset, span, startX, endX)
        drawHandle(startX, accent, leading = true)
        drawHandle(endX, accent, leading = false)
        if (playhead >= 0f) {
            val x = inset + span * playhead
            drawRect(ClipItColors.Text, Offset(x - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
        }
    }
}

private fun DrawScope.drawBars(
    peaks: List<Float>,
    inset: Float,
    span: Float,
    startX: Float,
    endX: Float,
) {
    if (peaks.isEmpty()) return
    val slot = span / peaks.size
    val gap = 1.dp.toPx()
    val radius = CornerRadius(2.dp.toPx())
    peaks.forEachIndexed { index, peak ->
        val center = inset + slot * (index + 0.5f)
        val height = size.height * (0.06f + 0.86f * displayLevel(peak))
        drawRoundRect(
            color = if (center in startX..endX) ClipItColors.Text else ClipItColors.WaveformDim,
            topLeft = Offset(center - slot / 2 + gap, (size.height - height) / 2),
            size = Size((slot - 2 * gap).coerceAtLeast(1f), height),
            cornerRadius = radius,
        )
    }
}

/** A trim line with its grip on the outside of the trimmed region. */
private fun DrawScope.drawHandle(
    x: Float,
    color: Color,
    leading: Boolean,
) {
    val line = 2.dp.toPx()
    drawRect(color, Offset(x - line / 2, 0f), Size(line, size.height))
    val width = HandleWidth.toPx()
    val top = HandleInset.toPx()
    val left = if (leading) x - width else x
    val outer = CornerRadius(7.dp.toPx())
    val grip =
        RoundRect(
            rect = Rect(left, top, left + width, size.height - top),
            topLeft = if (leading) outer else CornerRadius.Zero,
            bottomLeft = if (leading) outer else CornerRadius.Zero,
            topRight = if (leading) CornerRadius.Zero else outer,
            bottomRight = if (leading) CornerRadius.Zero else outer,
        )
    drawPath(Path().apply { addRoundRect(grip) }, color)
    drawRoundRect(
        color = ClipItColors.OnPad,
        topLeft = Offset(left + width / 2 - line / 2, size.height / 2 - 10.dp.toPx()),
        size = Size(line, 20.dp.toPx()),
        cornerRadius = CornerRadius(line / 2),
    )
}

internal val PreviewPeaks =
    List(56) { i ->
            val wave = abs(kotlin.math.sin(i * 0.55 + 1) * kotlin.math.cos(i * 0.21))
            (wave * wave).toFloat()
        }
        .toImmutableList()

@Preview
@Composable
private fun Preview_TrimWaveform_Trimmed() {
    ClipItPreview {
        TrimWaveform(
            peaks = PreviewPeaks,
            duration = 6.seconds,
            trim = TrimRange(1200.milliseconds, 4800.milliseconds),
            accent = ClipItColors.pad(0),
            playback = null,
            onTrimStartChange = {},
            onTrimEndChange = {},
        )
    }
}

@Preview
@Composable
private fun Preview_TrimWaveform_Full() {
    ClipItPreview {
        TrimWaveform(
            peaks = PreviewPeaks,
            duration = 6.seconds,
            trim = TrimRange.full(6.seconds),
            accent = ClipItColors.pad(3),
            playback = null,
            onTrimStartChange = {},
            onTrimEndChange = {},
        )
    }
}
