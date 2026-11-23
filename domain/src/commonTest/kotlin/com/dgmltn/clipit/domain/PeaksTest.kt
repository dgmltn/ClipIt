package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PeaksTest {
    @Test
    fun eachBucketHoldsItsLoudestSample() {
        val samples = shortArrayOf(0, 16384, -8192, 4096, 100, -32768)

        val peaks = computePeaks(samples, buckets = 3)

        assertContentEquals(floatArrayOf(0.5f, 0.25f, 1f), peaks)
    }

    @Test
    fun leftoverSamplesCountTowardsTheLastBucket() {
        val samples = shortArrayOf(0, 0, 0, 0, 16384)

        val peaks = computePeaks(samples, buckets = 2)

        assertContentEquals(floatArrayOf(0f, 0.5f), peaks)
    }

    @Test
    fun aRecordingShorterThanTheBucketCountLeavesTheRestSilent() {
        val samples = shortArrayOf(16384, -16384)

        val peaks = computePeaks(samples, buckets = 4)

        assertContentEquals(floatArrayOf(0.5f, 0.5f, 0f, 0f), peaks)
    }

    @Test
    fun anEmptyRecordingIsAllSilence() {
        assertContentEquals(floatArrayOf(0f, 0f), computePeaks(ShortArray(0), buckets = 2))
    }

    @Test
    fun zeroBucketsIsRejected() {
        assertFailsWith<IllegalArgumentException> { computePeaks(shortArrayOf(1), buckets = 0) }
    }

    @Test
    fun aLevelOnlyLooksAtTheSamplesThatWereRead() {
        val chunk = shortArrayOf(8192, -16384, 32767)

        assertEquals(0.5f, levelOf(chunk, count = 2))
    }

    @Test
    fun quietLevelsAreLiftedForDisplay() {
        assertEquals(0.5f, displayLevel(0.25f))
        assertEquals(1f, displayLevel(4f))
        assertEquals(0f, displayLevel(-1f))
    }
}
