package com.dgmltn.clipit.board

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemInfo
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.domain.ClipId
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private const val NewClipKey = "new-clip"

/**
 * The two-column board. In edit mode a pad can be picked up with a long press and dropped in a new
 * place, and the "New clip" tile follows the last pad. [dimmedExcept] draws the scrim over every
 * pad but that one, which is how the selected pad stays lit behind its action sheet.
 */
@Composable
fun PadGrid(
    pads: ImmutableList<PadUi>,
    editing: Boolean,
    dimmedExcept: ClipId?,
    onPadClick: (ClipId) -> Unit,
    onPadHold: (ClipId) -> Unit,
    onPadRelease: (ClipId) -> Unit,
    onMove: (id: ClipId, toIndex: Int) -> Unit,
    onNewClip: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val drag = remember(pads) { PadDrag(pads, gridState) }
    val currentOnMove by rememberUpdatedState(onMove)
    val haptics = LocalHapticFeedback.current
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        modifier =
            modifier.pointerInput(editing, drag) {
                if (!editing) return@pointerInput
                detectLongPressDrag(
                    onStart = { position ->
                        if (drag.start(position)) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    },
                    onDrag = drag::dragBy,
                    onEnd = { drag.end()?.let { (id, index) -> currentOnMove(id, index) } },
                )
            },
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(drag.order, key = { it.id.value }) { pad ->
            val lifted = drag.lifted == pad.id
            Pad(
                name = pad.name,
                length = pad.length,
                colorIndex = pad.colorIndex,
                playback = pad.playback,
                editing = editing,
                highlighted = pad.playback != null || dimmedExcept == pad.id || lifted,
                onClick = { onPadClick(pad.id) },
                onHold = { onPadHold(pad.id) },
                onRelease = { onPadRelease(pad.id) },
                modifier =
                    if (lifted) {
                        Modifier.zIndex(1f).graphicsLayer {
                            translationX = drag.offset.x
                            translationY = drag.offset.y
                            scaleX = 1.04f
                            scaleY = 1.04f
                        }
                    } else {
                        Modifier.animateItem().scrim(dimmedExcept != null && dimmedExcept != pad.id)
                    },
            )
        }
        if (editing) {
            item(key = NewClipKey) {
                NewClipTile(
                    onClick = onNewClip,
                    modifier = Modifier.animateItem().scrim(dimmedExcept != null),
                )
            }
        }
    }
}

private fun Modifier.scrim(dimmed: Boolean): Modifier =
    if (dimmed)
        drawWithContent {
            drawContent()
            drawRect(ClipItColors.Scrim)
        }
    else this

/**
 * A pad being dragged to a new place: the order while it moves, and how far it is from its slot.
 */
@Stable
private class PadDrag(
    pads: ImmutableList<PadUi>,
    private val gridState: LazyGridState,
) {
    var order by mutableStateOf(pads)
        private set

    var lifted by mutableStateOf<ClipId?>(null)
        private set

    var offset by mutableStateOf(Offset.Zero)
        private set

    private fun slot(id: ClipId): LazyGridItemInfo? =
        gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == id.value }

    /** Lifts the pad under [position]. False when there is none there. */
    fun start(position: Offset): Boolean {
        val touched =
            gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                item.key != NewClipKey && item.contains(position)
            }
        lifted = order.firstOrNull { it.id.value == touched?.key }?.id
        offset = Offset.Zero
        return lifted != null
    }

    fun dragBy(amount: Offset) {
        val id = lifted ?: return
        val from = slot(id) ?: return
        offset += amount
        val center = from.offset.toOffset() + offset + from.size.toSize().center()
        val over =
            gridState.layoutInfo.visibleItemsInfo.firstOrNull { item ->
                item.key != id.value && item.key != NewClipKey && item.contains(center)
            } ?: return
        val toIndex = order.indexOfFirst { it.id.value == over.key }
        val moved = order.toMutableList()
        moved.add(toIndex, moved.removeAt(moved.indexOfFirst { it.id == id }))
        order = moved.toImmutableList()
        // The pad now belongs to the slot it is over, so measure the drag from there instead.
        offset += (from.offset - over.offset).toOffset()
    }

    /** Drops the pad, returning where it landed if it moved. */
    fun end(): Pair<ClipId, Int>? {
        val id = lifted ?: return null
        lifted = null
        offset = Offset.Zero
        return id to order.indexOfFirst { it.id == id }
    }
}

/**
 * A drag that starts with a long press. It watches the pointer before the pads do, because a pad
 * claims the press for its own tap and the stock long-press detector gives up on a claimed press.
 */
private suspend fun PointerInputScope.detectLongPressDrag(
    onStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onEnd: () -> Unit,
) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val releasedOrMoved =
            withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                while (true) {
                    val change =
                        awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull {
                            it.id == down.id
                        }
                    val moved = change?.let { (it.position - down.position).getDistance() }
                    if (
                        change == null || !change.pressed || moved!! > viewConfiguration.touchSlop
                    ) {
                        break
                    }
                }
            }
        if (releasedOrMoved != null) return@awaitEachGesture
        onStart(down.position)
        try {
            while (true) {
                val change =
                    awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull {
                        it.id == down.id
                    } ?: break
                val released = !change.pressed
                if (!released) onDrag(change.positionChange())
                // Claimed here so the pad underneath does not also treat this as a tap.
                change.consume()
                if (released) break
            }
        } finally {
            onEnd()
        }
    }
}

private fun LazyGridItemInfo.contains(position: Offset): Boolean =
    position.x >= offset.x &&
        position.x < offset.x + size.width &&
        position.y >= offset.y &&
        position.y < offset.y + size.height

private fun androidx.compose.ui.geometry.Size.center(): Offset = Offset(width / 2, height / 2)

private operator fun IntOffset.minus(other: IntOffset): IntOffset =
    IntOffset(x - other.x, y - other.y)

internal val PreviewPads =
    persistentListOf(
        PadUi(ClipId("1"), "Airhorn", 0, "0:03", null),
        PadUi(ClipId("2"), "Rimshot", 1, "0:01", null),
        PadUi(ClipId("3"), "Applause", 2, "0:05", null),
        PadUi(ClipId("4"), "Door knock", 3, "0:02", null),
        PadUi(ClipId("5"), "Whoosh", 4, "0:01", null),
    )

@Preview
@Composable
private fun Preview_PadGrid_Board() {
    ClipItPreview(padding = 0.dp) {
        PadGrid(
            pads = PreviewPads,
            editing = false,
            dimmedExcept = null,
            onPadClick = {},
            onPadHold = {},
            onPadRelease = {},
            onMove = { _, _ -> },
            onNewClip = {},
            contentPadding = PaddingValues(16.dp),
        )
    }
}

@Preview
@Composable
private fun Preview_PadGrid_EditingWithSelection() {
    ClipItPreview(padding = 0.dp) {
        PadGrid(
            pads = PreviewPads,
            editing = true,
            dimmedExcept = ClipId("1"),
            onPadClick = {},
            onPadHold = {},
            onPadRelease = {},
            onMove = { _, _ -> },
            onNewClip = {},
            contentPadding = PaddingValues(16.dp),
        )
    }
}
