package com.dgmltn.clipit.board

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.design.ConfirmDialog
import com.dgmltn.clipit.design.PillButton
import com.dgmltn.clipit.design.ScreenTitle
import com.dgmltn.clipit.domain.ClipId
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** The board. With [editing] it is "Edit board": pads open their actions instead of playing. */
@Composable
fun BoardScreen(
    editing: Boolean,
    onToggleEditing: () -> Unit,
    onNewClip: () -> Unit,
    onEditClip: (ClipId) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BoardViewModel = koinViewModel(parameters = { parametersOf(editing) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    BoardContent(
        state = state,
        editing = editing,
        onToggleEditing = onToggleEditing,
        onNewClip = onNewClip,
        onPadClick = viewModel::onPadClick,
        onPadHold = viewModel::onPadHold,
        onPadRelease = viewModel::onPadRelease,
        onMove = viewModel::onMove,
        onDismissActions = viewModel::onDismissActions,
        onEditClip = { id ->
            viewModel.onDismissActions()
            onEditClip(id)
        },
        onDuplicate = viewModel::onDuplicate,
        onDelete = viewModel::onDelete,
        onCancelDelete = viewModel::onCancelDelete,
        onConfirmDelete = viewModel::onConfirmDelete,
        modifier = modifier,
    )
}

@Composable
fun BoardContent(
    state: BoardUiState,
    editing: Boolean,
    onToggleEditing: () -> Unit,
    onNewClip: () -> Unit,
    onPadClick: (ClipId) -> Unit,
    onPadHold: (ClipId) -> Unit,
    onPadRelease: (ClipId) -> Unit,
    onMove: (id: ClipId, toIndex: Int) -> Unit,
    onDismissActions: () -> Unit,
    onEditClip: (ClipId) -> Unit,
    onDuplicate: (ClipId) -> Unit,
    onDelete: (ClipId) -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = state.selected
    Box(modifier = modifier.fillMaxSize().background(ClipItColors.Background)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            BoardHeader(
                editing = editing,
                onToggleEditing = onToggleEditing,
                modifier =
                    Modifier.drawWithContent {
                        drawContent()
                        if (selected != null) drawRect(ClipItColors.Scrim)
                    },
            )
            val navigationBar = WindowInsets.navigationBars.asPaddingValues()
            PadGrid(
                pads = state.pads,
                editing = editing,
                dimmedExcept = selected?.id,
                onPadClick = onPadClick,
                onPadHold = onPadHold,
                onPadRelease = onPadRelease,
                onMove = onMove,
                onNewClip = onNewClip,
                contentPadding =
                    PaddingValues(
                        start = 16.dp,
                        top = 8.dp,
                        end = 16.dp,
                        bottom = 16.dp + navigationBar.calculateBottomPadding(),
                    ),
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (state.loaded && state.pads.isEmpty() && !editing) {
            Text(
                "Tap the pencil to record your first clip.",
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                style = ClipItTheme.typography.body,
                color = ClipItColors.TextMuted,
            )
        }
        if (selected != null) {
            BackHandler(onBack = onDismissActions)
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClickLabel = "Close",
                            onClick = onDismissActions,
                        )
            )
        }
        AnimatedVisibility(
            visible = selected != null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically { it },
            exit = slideOutVertically { it },
        ) {
            // Keeps the last pad on screen while the sheet slides away.
            val shown = remember { arrayOfNulls<PadUi>(1) }
            if (selected != null) shown[0] = selected
            shown[0]?.let { pad ->
                PadActionsSheet(
                    name = pad.name,
                    length = pad.length,
                    colorIndex = pad.colorIndex,
                    onEdit = { onEditClip(pad.id) },
                    onDuplicate = { onDuplicate(pad.id) },
                    onDelete = { onDelete(pad.id) },
                )
            }
        }
    }
    state.deleting?.let { pad ->
        ConfirmDialog(
            title = "Delete this clip?",
            body = "${pad.name} will be removed from the board and can't be recovered.",
            dismiss = "Cancel",
            confirm = "Delete",
            onDismiss = onCancelDelete,
            onConfirm = onConfirmDelete,
        )
    }
}

@Composable
private fun BoardHeader(
    editing: Boolean,
    onToggleEditing: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(start = 24.dp, top = 28.dp, end = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ScreenTitle(if (editing) "Edit board" else "ClipIt", modifier = Modifier.weight(1f))
        if (editing) {
            PillButton(
                text = "Done",
                onClick = onToggleEditing,
                modifier = Modifier.size(width = 88.dp, height = 48.dp),
                textStyle = ClipItTheme.typography.buttonSmall,
            )
        } else {
            Box(
                modifier =
                    Modifier.size(48.dp)
                        .clip(CircleShape)
                        .background(ClipItColors.Surface)
                        .clickable(
                            onClickLabel = "Edit board",
                            role = Role.Button,
                            onClick = onToggleEditing,
                        ),
                contentAlignment = Alignment.Center,
            ) {
                ClipItIcon.Edit(contentDescription = "Edit board", tint = ClipItColors.Text)
            }
        }
    }
}

@Composable
private fun PreviewBoard(
    state: BoardUiState,
    editing: Boolean,
) {
    ClipItPreview(padding = 0.dp) {
        BoardContent(
            state = state,
            editing = editing,
            onToggleEditing = {},
            onNewClip = {},
            onPadClick = {},
            onPadHold = {},
            onPadRelease = {},
            onMove = { _, _ -> },
            onDismissActions = {},
            onEditClip = {},
            onDuplicate = {},
            onDelete = {},
            onCancelDelete = {},
            onConfirmDelete = {},
        )
    }
}

@Preview
@Composable
private fun Preview_BoardContent_Empty() {
    PreviewBoard(BoardUiState(loaded = true), editing = false)
}

@Preview
@Composable
private fun Preview_BoardContent_Pads() {
    PreviewBoard(BoardUiState(pads = PreviewPads), editing = false)
}

@Preview
@Composable
private fun Preview_BoardContent_Editing() {
    PreviewBoard(BoardUiState(pads = PreviewPads), editing = true)
}

@Preview
@Composable
private fun Preview_BoardContent_ActionSheet() {
    PreviewBoard(BoardUiState(pads = PreviewPads, selected = PreviewPads.first()), editing = true)
}
