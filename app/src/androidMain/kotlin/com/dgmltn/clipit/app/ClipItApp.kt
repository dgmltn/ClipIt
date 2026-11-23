package com.dgmltn.clipit.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dgmltn.clipit.board.BoardScreen
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.domain.AppVisibility
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.DraftInbox
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderState
import com.dgmltn.clipit.editor.EditClipScreen
import com.dgmltn.clipit.editor.EditTarget
import com.dgmltn.clipit.recorder.NewClipScreen
import com.dgmltn.clipit.recorder.RecordingScreen
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

/** The whole app: the theme, and every screen on one back stack with the board at its root. */
@Composable
fun ClipItApp(modifier: Modifier = Modifier) {
    ClipItTheme {
        val backStack = rememberNavBackStack(clipItNavConfiguration, BoardKey)
        TrackVisibility()
        OpenFinishedTakes(backStack)
        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<BoardKey> {
                        BoardScreen(
                            editing = false,
                            onToggleEditing = { backStack.add(BoardEditKey) },
                            onNewClip = {},
                            onEditClip = {},
                        )
                    }
                    entry<BoardEditKey> {
                        BoardScreen(
                            editing = true,
                            onToggleEditing = { backStack.showOnBoard() },
                            onNewClip = { backStack.showOnBoard(NewClipKey) },
                            onEditClip = { backStack.add(EditClipKey(it.value)) },
                        )
                    }
                    entry<NewClipKey> {
                        NewClipScreen(
                            onBack = { backStack.showOnBoard() },
                            onStart = { backStack.showOnBoard(RecordingKey) },
                        )
                    }
                    entry<RecordingKey> {
                        RecordingScreen(onClose = { backStack.close(RecordingKey) })
                    }
                    entry<EditDraftKey> { key ->
                        EditClipScreen(
                            target = EditTarget.NewRecording(ClipId(key.draftId)),
                            onBack = { backStack.close(key) },
                            onFinish = { backStack.close(key) },
                        )
                    }
                    entry<EditClipKey> { key ->
                        EditClipScreen(
                            target = EditTarget.Existing(ClipId(key.clipId)),
                            onBack = { backStack.removeLastOrNull() },
                            onFinish = { backStack.showOnBoard() },
                        )
                    }
                },
        )
    }
}

/** Leaves just the board, with [screen] on top of it when given. */
private fun NavBackStack<NavKey>.showOnBoard(screen: NavKey? = null) {
    while (size > 1) removeAt(lastIndex)
    if (screen != null) add(screen)
}

/** Returns to the board, unless [screen] has already been replaced by something else. */
private fun NavBackStack<NavKey>.close(screen: NavKey) {
    if (lastOrNull() == screen) showOnBoard()
}

@Composable
private fun TrackVisibility(visibility: AppVisibility = koinInject()) {
    LifecycleStartEffect(visibility) {
        visibility.visible.value = true
        onStopOrDispose { visibility.visible.value = false }
    }
}

/**
 * Opens Edit clip for a take as soon as there is one to show: a take that just ended while the app
 * is in front, one picked from its notification, or one still waiting unsaved. A take that is still
 * running gets the Recording screen instead.
 */
@Composable
private fun OpenFinishedTakes(
    backStack: NavBackStack<NavKey>,
    recorder: Recorder = koinInject(),
    drafts: DraftRepository = koinInject(),
    inbox: DraftInbox = koinInject(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(backStack, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            launch {
                recorder.finishedTakes.collect { backStack.showOnBoard(EditDraftKey(it.id.value)) }
            }
            // Takes made from the floating control wait as drafts. Whenever the board is showing
            // and nothing is recording, the oldest one opens, so they are worked through in order.
            launch {
                combine(
                        drafts.observeDrafts(),
                        recorder.state.map { it is RecorderState.Recording }.distinctUntilChanged(),
                        snapshotFlow { backStack.lastOrNull() == BoardKey },
                    ) { waiting, recording, onBoard ->
                        waiting.lastOrNull().takeIf { onBoard && !recording }
                    }
                    .filterNotNull()
                    .collect { draft ->
                        // The list can lag a moment behind a draft that was just saved or thrown
                        // away, so the draft is looked up again before it is opened.
                        val waiting = drafts.draft(draft.id) != null
                        if (
                            waiting &&
                                inbox.pending.value == null &&
                                backStack.lastOrNull() == BoardKey
                        ) {
                            backStack.showOnBoard(EditDraftKey(draft.id.value))
                        }
                    }
            }
            // A take started from the floating control is still running when the app comes back.
            launch {
                recorder.state
                    .map { it is RecorderState.Recording }
                    .distinctUntilChanged()
                    .collect { recording ->
                        if (recording && backStack.lastOrNull() != RecordingKey) {
                            backStack.showOnBoard(RecordingKey)
                        }
                    }
            }
            inbox.pending.filterNotNull().collect { id ->
                inbox.pending.value = null
                backStack.showOnBoard(EditDraftKey(id.value))
            }
        }
    }
}
