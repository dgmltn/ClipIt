package com.dgmltn.clipit.domain

import kotlin.jvm.JvmInline
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.collections.immutable.ImmutableList

@JvmInline value class ClipId(val value: String)

/** The audible part of a recording. Trimming only ever changes this, never the audio file. */
data class TrimRange(
    val start: Duration,
    val end: Duration,
) {
    val length: Duration
        get() = end - start

    companion object {
        fun full(duration: Duration): TrimRange = TrimRange(Duration.ZERO, duration)
    }
}

/** How a recording is laid out on disk: 16-bit PCM in a WAV file. */
data class AudioFormat(
    val sampleRate: Int,
    val channels: Int,
)

/** A pad on the board. */
data class Clip(
    val id: ClipId,
    val name: String,
    val colorIndex: Int,
    val audioPath: String,
    val format: AudioFormat,
    val duration: Duration,
    val trim: TrimRange,
    val peaks: ImmutableList<Float>,
    val sortIndex: Int,
    val createdAt: Instant,
)

/** A finished take that has not been saved to the board yet. */
data class Draft(
    val id: ClipId,
    val audioPath: String,
    val format: AudioFormat,
    val duration: Duration,
    val source: CaptureSource,
    val createdAt: Instant,
)

const val PadColorCount = 6

/** Bars in the Edit clip waveform, and so the number of peaks stored with a clip. */
const val WaveformBuckets = 56
