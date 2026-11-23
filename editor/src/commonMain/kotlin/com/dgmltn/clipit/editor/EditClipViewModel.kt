package com.dgmltn.clipit.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.PadColorCount
import com.dgmltn.clipit.domain.SoundPlayer
import com.dgmltn.clipit.domain.TrimRange
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The shortest clip the trim handles allow. */
val MinTrimLength: Duration = 100.milliseconds

class EditClipViewModel(
    private val target: EditTarget,
    private val clips: ClipRepository,
    private val drafts: DraftRepository,
    private val audio: AudioLibrary,
    private val player: SoundPlayer,
) : ViewModel() {
    private val previewId =
        ClipId(
            "preview:" +
                when (target) {
                    is EditTarget.NewRecording -> target.draft.value
                    is EditTarget.Existing -> target.clip.value
                }
        )
    private val mutableState =
        MutableStateFlow(EditClipUiState(isNew = target is EditTarget.NewRecording))
    private val mutableFinished = Channel<Unit>(Channel.BUFFERED)
    private var draft: Draft? = null
    private var clip: Clip? = null

    val state: StateFlow<EditClipUiState> = mutableState.asStateFlow()

    /** Fires once the clip is saved or discarded, or turns out to be gone: time to leave. */
    val finished: Flow<Unit> = mutableFinished.receiveAsFlow()

    init {
        viewModelScope.launch { load() }
        viewModelScope.launch {
            player.playing.collect { playing ->
                mutableState.update { it.copy(playback = playing[previewId]) }
            }
        }
    }

    private suspend fun load() {
        when (target) {
            is EditTarget.NewRecording -> {
                val draft = drafts.draft(target.draft)
                this.draft = draft
                if (draft == null) {
                    mutableFinished.send(Unit)
                    return
                }
                val peaks = audio.peaks(draft.audioPath)
                mutableState.update {
                    it.copy(
                        loaded = true,
                        name = clips.nextName(),
                        colorIndex = clips.observeClips().first().size % PadColorCount,
                        peaks = peaks.toImmutableList(),
                        duration = draft.duration,
                        trim = audio.audibleRange(draft.audioPath),
                    )
                }
            }
            is EditTarget.Existing -> {
                val clip = clips.clip(target.clip)
                this.clip = clip
                if (clip == null) {
                    mutableFinished.send(Unit)
                    return
                }
                mutableState.update {
                    it.copy(
                        loaded = true,
                        name = clip.name,
                        colorIndex = clip.colorIndex,
                        peaks = clip.peaks,
                        duration = clip.duration,
                        trim = clip.trim,
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        mutableState.update { it.copy(name = name) }
    }

    fun onColorChange(colorIndex: Int) {
        mutableState.update { it.copy(colorIndex = colorIndex) }
    }

    fun onTrimStartChange(start: Duration) {
        player.stop(previewId)
        mutableState.update {
            val latest = (it.trim.end - MinTrimLength).coerceAtLeast(Duration.ZERO)
            it.copy(trim = it.trim.copy(start = start.coerceIn(Duration.ZERO, latest)))
        }
    }

    fun onTrimEndChange(end: Duration) {
        player.stop(previewId)
        mutableState.update {
            val earliest = (it.trim.start + MinTrimLength).coerceAtMost(it.duration)
            it.copy(trim = it.trim.copy(end = end.coerceIn(earliest, it.duration)))
        }
    }

    fun onResetTrim() {
        player.stop(previewId)
        mutableState.update { it.copy(trim = TrimRange.full(it.duration)) }
    }

    fun onTogglePreview() {
        val path = draft?.audioPath ?: clip?.audioPath ?: return
        if (state.value.playback != null) player.stop(previewId)
        else player.play(previewId, path, state.value.trim)
    }

    /** "Save to board" for a new recording, "Save changes" for an existing clip. */
    fun onSave() {
        val edited = state.value
        finish {
            draft?.let { clips.saveDraft(it, edited.clipName(), edited.colorIndex, edited.trim) }
            clip?.let { clips.update(it.edited(edited)) }
        }
    }

    fun onSaveAsNew() {
        val edited = state.value
        finish { clip?.let { clips.saveAsNew(it.edited(edited)) } }
    }

    fun onDiscard() {
        finish { draft?.let { drafts.discard(it.id) } }
    }

    private fun finish(action: suspend () -> Unit) {
        player.stop(previewId)
        viewModelScope.launch {
            action()
            mutableFinished.send(Unit)
        }
    }

    override fun onCleared() {
        player.stop(previewId)
    }

    private fun EditClipUiState.clipName(): String = name.trim().ifEmpty { "Clip" }

    private fun Clip.edited(edited: EditClipUiState): Clip =
        copy(name = edited.clipName(), colorIndex = edited.colorIndex, trim = edited.trim)
}
