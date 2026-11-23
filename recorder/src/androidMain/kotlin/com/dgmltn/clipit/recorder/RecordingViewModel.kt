package com.dgmltn.clipit.recorder

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderState
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Immutable
data class RecordingUiState(
    /** False once the take has ended, however it ended: the screen has nothing left to show. */
    val recording: Boolean = true,
    val source: CaptureSource = CaptureSource.Device,
    val elapsed: Duration = Duration.ZERO,
    val levels: ImmutableList<Float> = persistentListOf(),
)

class RecordingViewModel(private val recorder: Recorder) : ViewModel() {
    val state: StateFlow<RecordingUiState> =
        recorder.state
            .map { recorder ->
                when (recorder) {
                    is RecorderState.Recording ->
                        RecordingUiState(
                            source = recorder.source,
                            elapsed = recorder.elapsed,
                            levels = recorder.levels,
                        )
                    else -> RecordingUiState(recording = false)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), RecordingUiState())

    fun onStop() {
        recorder.stopClip()
    }

    /** Also what leaving the screen does: nothing else in the app could stop the take. */
    fun onDiscard() {
        recorder.discardClip()
    }
}
