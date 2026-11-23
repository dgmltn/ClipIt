package com.dgmltn.clipit.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.SoundPlayer
import com.dgmltn.clipit.domain.formatPadLength
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The board, both for playing pads and, with [editing], for rearranging them. */
class BoardViewModel(
    private val editing: Boolean,
    private val clips: ClipRepository,
    private val player: SoundPlayer,
) : ViewModel() {
    private data class Selection(
        val selected: ClipId? = null,
        val deleting: ClipId? = null,
    )

    private val selection = MutableStateFlow(Selection())
    private var board: List<Clip> = emptyList()

    val state: StateFlow<BoardUiState> =
        combine(clips.observeClips(), player.playing, selection) { clips, playing, selection ->
                board = clips
                val pads = clips.map { it.toPad(playing[it.id]) }
                BoardUiState(
                    loaded = true,
                    pads = pads.toImmutableList(),
                    selected = pads.firstOrNull { it.id == selection.selected },
                    deleting = pads.firstOrNull { it.id == selection.deleting },
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), BoardUiState())

    /**
     * Plays the pad in place of whatever was playing, or stops it if it is the one playing. In edit
     * mode, opens its actions instead.
     */
    fun onPadClick(id: ClipId) {
        if (editing) {
            selection.update { it.copy(selected = id) }
            return
        }
        if (id in player.playing.value) player.stop(id) else play(id, loop = false)
    }

    /** A pad that is held down loops until it is let go. */
    fun onPadHold(id: ClipId) {
        if (!editing) play(id, loop = true)
    }

    /** Letting go of a held pad cuts its sound off. A pad that was only tapped plays on. */
    fun onPadRelease(id: ClipId) {
        if (player.playing.value[id]?.looping == true) player.stop(id)
    }

    private fun play(
        id: ClipId,
        loop: Boolean,
    ) {
        val clip = board.firstOrNull { it.id == id } ?: return
        player.stopAll()
        player.play(id, clip.audioPath, clip.trim, loop)
    }

    fun onDismissActions() {
        selection.update { it.copy(selected = null) }
    }

    fun onDuplicate(id: ClipId) {
        onDismissActions()
        viewModelScope.launch { clips.duplicate(id) }
    }

    fun onDelete(id: ClipId) {
        selection.value = Selection(deleting = id)
    }

    fun onCancelDelete() {
        selection.update { it.copy(deleting = null) }
    }

    fun onConfirmDelete() {
        val id = selection.value.deleting ?: return
        selection.value = Selection()
        player.stop(id)
        viewModelScope.launch { clips.delete(id) }
    }

    fun onMove(
        id: ClipId,
        toIndex: Int,
    ) {
        viewModelScope.launch { clips.move(id, toIndex) }
    }
}

private fun Clip.toPad(playback: Playback?): PadUi =
    PadUi(
        id = id,
        name = name,
        colorIndex = colorIndex,
        length = trim.length.formatPadLength(),
        playback = playback,
    )
