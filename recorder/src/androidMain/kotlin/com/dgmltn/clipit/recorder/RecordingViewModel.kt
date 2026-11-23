package com.dgmltn.clipit.recorder

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderSettings
import com.dgmltn.clipit.domain.RecorderState
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class RecordingUiState(
    /** False once the take has ended, however it ended: the screen has nothing left to show. */
    val recording: Boolean = true,
    val source: CaptureSource = CaptureSource.Device,
    val elapsed: Duration = Duration.ZERO,
    val levels: ImmutableList<Float> = persistentListOf(),
    val floatingControl: Boolean = false,
)

class RecordingViewModel(
    private val recorder: Recorder,
    private val settings: RecorderSettings,
) : ViewModel() {
    val state: StateFlow<RecordingUiState> =
        combine(recorder.state, settings.floatingControl) { recorder, floatingControl ->
                when (recorder) {
                    is RecorderState.Recording ->
                        RecordingUiState(
                            source = recorder.source,
                            elapsed = recorder.elapsed,
                            levels = recorder.levels,
                            floatingControl = floatingControl,
                        )
                    else -> RecordingUiState(recording = false, floatingControl = floatingControl)
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), RecordingUiState())

    fun onFloatingControlChange(enabled: Boolean) {
        viewModelScope.launch { settings.setFloatingControl(enabled) }
    }

    fun onStop() {
        endTake { recorder.stopClip() }
    }

    fun onDiscard() {
        endTake { recorder.discardClip() }
    }

    /**
     * Leaving the screen. With the floating control the take carries on under it; without it
     * nothing else could stop the take, so it is thrown away.
     */
    fun onLeave() {
        viewModelScope.launch { if (!settings.floatingControl.first()) recorder.discardClip() }
    }

    /** Ends the take, and the session with it unless the floating control can start another. */
    private fun endTake(end: () -> Unit) {
        viewModelScope.launch {
            end()
            if (!settings.floatingControl.first()) recorder.endSession()
        }
    }
}
