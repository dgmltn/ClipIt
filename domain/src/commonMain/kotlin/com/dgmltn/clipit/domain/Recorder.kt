package com.dgmltn.clipit.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Records clips within a capture session. Opening a session is the platform's job. */
interface Recorder {
    val state: StateFlow<RecorderState>

    /** Every take that ended as a draft, whether it was stopped or ran to [MaxTakeLength]. */
    val finishedTakes: Flow<Draft>

    fun startClip()

    fun stopClip()

    /** Stops the current take and throws it away. */
    fun discardClip()

    fun endSession()
}
