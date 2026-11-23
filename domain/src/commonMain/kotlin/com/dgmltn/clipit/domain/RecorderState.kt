package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.ImmutableList

sealed interface RecorderState {
    /** No capture session: starting one needs the app in front, for Android's consent. */
    data object Inactive : RecorderState

    /** A session is open and a clip can be started from anywhere. */
    data class Ready(val source: CaptureSource) : RecorderState

    data class Recording(
        val source: CaptureSource,
        val elapsed: Duration,
        val levels: ImmutableList<Float>,
    ) : RecorderState
}

/** A take stops itself at this length. */
val MaxTakeLength: Duration = 60.seconds
