package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlin.time.TimeMark
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.coroutines.flow.StateFlow

/** A sound that is playing: enough to draw how far along it is. */
data class Playback(
    val startedAt: TimeMark,
    val length: Duration,
    /** Starts over each time it reaches the end, until the loop is ended. */
    val looping: Boolean = false,
) {
    /** 0 at the start, 1 once the sound has played through. A looping sound starts again at 0. */
    fun progress(): Float {
        val passes = (startedAt.elapsedNow() / length).toFloat()
        return if (looping) passes % 1f else passes.coerceIn(0f, 1f)
    }

    /** How far into the current pass the sound is. */
    fun position(): Duration = length * progress().toDouble()
}

/** Plays recordings. Different sounds overlap; starting one again restarts it. */
interface SoundPlayer {
    /** The sounds playing now, by the id each was started under. */
    val playing: StateFlow<ImmutableMap<ClipId, Playback>>

    /** Plays the [trim] part of the recording at [audioPath], over and over if [loop] is set. */
    fun play(
        id: ClipId,
        audioPath: String,
        trim: TrimRange,
        loop: Boolean = false,
    )

    /** Lets a looping sound play to its end one last time. */
    fun endLoop(id: ClipId)

    fun stop(id: ClipId)

    fun stopAll()
}
