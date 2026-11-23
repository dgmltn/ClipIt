package com.dgmltn.clipit.domain

import kotlin.math.abs
import kotlin.math.sqrt

private const val FullScale = 32768f

/**
 * The loudest sample in each of [buckets] equal slices of [samples], as 0..1. Samples left over
 * after an even split go to the last bucket, and a recording shorter than [buckets] samples leaves
 * its trailing buckets silent.
 */
fun computePeaks(
    samples: ShortArray,
    buckets: Int,
): FloatArray {
    require(buckets > 0) { "buckets must be positive" }
    val size = maxOf(samples.size / buckets, 1)
    return FloatArray(buckets) { bucket ->
        val from = bucket * size
        val to = if (bucket == buckets - 1) samples.size else minOf(from + size, samples.size)
        samples.peak(from, to) / FullScale
    }
}

/** The loudest of the first [count] samples as 0..1: one value of the live meter. */
fun levelOf(
    samples: ShortArray,
    count: Int = samples.size,
): Float = samples.peak(0, count) / FullScale

/** Lifts quiet levels so a soft clip does not draw as a flat line. */
fun displayLevel(level: Float): Float = sqrt(level.coerceIn(0f, 1f))

private fun ShortArray.peak(
    from: Int,
    to: Int,
): Int {
    var peak = 0
    for (i in from until to) peak = maxOf(peak, abs(this[i].toInt()))
    return peak
}
