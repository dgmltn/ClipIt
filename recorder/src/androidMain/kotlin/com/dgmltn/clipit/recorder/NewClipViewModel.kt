package com.dgmltn.clipit.recorder

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.RecorderSettings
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
    /** Whether the user has already been asked to let the floating control show over other apps. */
    val floatingControlOffered: Boolean = true,
)

class NewClipViewModel(private val settings: RecorderSettings) : ViewModel() {
    val state: StateFlow<NewClipUiState> =
        combine(settings.lastSource, settings.floatingControlOffered, ::NewClipUiState)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5.seconds), NewClipUiState())

    fun onSourceChange(source: CaptureSource) {
        viewModelScope.launch { settings.setLastSource(source) }
    }

    fun onFloatingControlOffered() {
        viewModelScope.launch { settings.setFloatingControlOffered() }
    }
}
