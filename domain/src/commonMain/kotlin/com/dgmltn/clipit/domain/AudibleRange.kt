package com.dgmltn.clipit.domain

import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Kept before the first sound, so its attack is not clipped. */
val SilenceLeadIn: Duration = 30.milliseconds

/** Kept after the last sound, so a decaying tail is not cut short. */
val SilenceTail: Duration = 150.milliseconds

/** Below this (about -40 dBFS) nothing counts as sound, however quiet the recording. */
private const val NoiseFloor = 328

/** A sample this far below the recording's loudest one is background, not the sound itself. */
private const val RelativeFloor = 0.02f

/**
 * The part of the recording that has sound in it, with [SilenceLeadIn] and [SilenceTail] left
 * around it. A recording with no sound at all keeps its full length.
 */
fun PcmAudio.audibleRange(): TrimRange {
    val peak = samples.maxOfOrNull { abs(it.toInt()) } ?: 0
    if (peak < NoiseFloor) return TrimRange.full(duration)
    val threshold = maxOf(NoiseFloor, (peak * RelativeFloor).toInt())
    val first = samples.indexOfFirst { abs(it.toInt()) >= threshold } / format.channels
    val last = samples.indexOfLast { abs(it.toInt()) >= threshold } / format.channels
    return TrimRange(
        start = (timeOf(first) - SilenceLeadIn).coerceAtLeast(Duration.ZERO),
        end = (timeOf(last + 1) + SilenceTail).coerceAtMost(duration),
    )
}

private fun PcmAudio.timeOf(frame: Int): Duration = (frame * 1000L / format.sampleRate).milliseconds
