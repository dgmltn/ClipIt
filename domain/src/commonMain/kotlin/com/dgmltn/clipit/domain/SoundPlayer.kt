package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.coroutines.flow.StateFlow

/** A sound that is playing: enough to draw how far along it is. */
data class Playback(
    val startedAt: TimeMark,
    val length: Duration,
) {
    /** 0 at the start, 1 once the sound has played through. */
    fun progress(): Float = (startedAt.elapsedNow() / length).toFloat().coerceIn(0f, 1f)
}

/** Plays recordings. Different sounds overlap; starting one again restarts it. */
interface SoundPlayer {
    /** The sounds playing now, by the id each was started under. */
    val playing: StateFlow<ImmutableMap<ClipId, Playback>>

    /** Plays the [trim] part of the recording at [audioPath]. */
    fun play(
        id: ClipId,
        audioPath: String,
        trim: TrimRange,
    )

    fun stop(id: ClipId)

    fun stopAll()
}
