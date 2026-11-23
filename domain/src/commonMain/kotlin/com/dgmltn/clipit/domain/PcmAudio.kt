package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** A whole recording in memory: 16-bit samples with the channels interleaved. */
class PcmAudio(
    val format: AudioFormat,
    val samples: ShortArray,
) {
    val frames: Int
        get() = samples.size / format.channels

    val duration: Duration
        get() = (frames.toDouble() / format.sampleRate).seconds

    /** The frame playing at [position], kept inside the recording. */
    fun frameAt(position: Duration): Int =
        (position.inWholeMicroseconds * format.sampleRate / 1_000_000).toInt().coerceIn(0, frames)
}
