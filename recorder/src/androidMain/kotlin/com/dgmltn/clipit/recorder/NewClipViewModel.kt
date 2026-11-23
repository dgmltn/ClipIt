package com.dgmltn.clipit.recorder

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderSettings
import com.dgmltn.clipit.domain.RecorderState
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class NewClipUiState(
    val source: CaptureSource = CaptureSource.Device,
    val floatingControl: Boolean = false,
)

class NewClipViewModel(
    private val settings: RecorderSettings,
    private val recorder: Recorder,
) : ViewModel() {
    val state: StateFlow<NewClipUiState> =
        combine(settings.lastSource, settings.floatingControl, ::NewClipUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), NewClipUiState())

    fun onSourceChange(source: CaptureSource) {
        viewModelScope.launch { settings.setLastSource(source) }
    }

    fun onFloatingControlChange(enabled: Boolean) {
        viewModelScope.launch { settings.setFloatingControl(enabled) }
    }

    /**
     * Starts a clip in the session that is already open, if it records from [source]. Returns
     * false when a new session is needed, which only the screen can ask Android for.
     */
    fun startInOpenSession(source: CaptureSource): Boolean {
        val open = recorder.state.value
        if (open is RecorderState.Ready && open.source == source) {
            recorder.startClip()
            return true
        }
        if (open !is RecorderState.Inactive) recorder.endSession()
        return false
    }
}
