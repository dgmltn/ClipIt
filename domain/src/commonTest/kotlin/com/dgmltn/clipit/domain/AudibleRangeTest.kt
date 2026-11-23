package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class AudibleRangeTest {
    private val mono = AudioFormat(sampleRate = 1000, channels = 1)
    private val stereo = AudioFormat(sampleRate = 1000, channels = 2)

    /** [length] of audio that is silent except for [level] between [from] and [to] (in ms). */
    private fun audio(
        format: AudioFormat,
        lengthMs: Int,
        from: Int,
        to: Int,
        level: Short = 16384,
    ): PcmAudio {
        val samples = ShortArray(lengthMs * format.channels)
        for (frame in from until to) {
            for (channel in 0 until format.channels) samples[frame * format.channels + channel] =
                level
        }
        return PcmAudio(format, samples)
    }

    @Test
    fun silenceAtBothEndsIsLeftOutWithALittleRoomAroundTheSound() {
        val range = audio(mono, lengthMs = 5000, from = 1000, to = 3000).audibleRange()

        assertEquals(1.seconds - SilenceLeadIn, range.start)
        assertEquals(3.seconds + SilenceTail, range.end)
    }

    @Test
    fun aSoundThatFillsTheRecordingKeepsAllOfIt() {
        val range = audio(mono, lengthMs = 2000, from = 0, to = 2000).audibleRange()

        assertEquals(TrimRange.full(2.seconds), range)
    }

    @Test
    fun aSilentRecordingIsLeftUntrimmed() {
        val range = PcmAudio(mono, ShortArray(3000)).audibleRange()

        assertEquals(TrimRange.full(3.seconds), range)
    }

    @Test
    fun anEmptyRecordingHasAnEmptyRange() {
        assertEquals(TrimRange.full(0.seconds), PcmAudio(mono, ShortArray(0)).audibleRange())
    }

    @Test
    fun stereoIsMeasuredInFrames() {
        val range = audio(stereo, lengthMs = 4000, from = 2000, to = 2500).audibleRange()

        assertEquals(2.seconds - SilenceLeadIn, range.start)
        assertEquals(2500.milliseconds + SilenceTail, range.end)
    }

    @Test
    fun aSoundInOnlyOneChannelStillCounts() {
        val samples = ShortArray(4000)
        for (frame in 1000 until 1500) samples[frame * 2 + 1] = 16384

        val range = PcmAudio(stereo, samples).audibleRange()

        assertEquals(1.seconds - SilenceLeadIn, range.start)
    }

    @Test
    fun backgroundHissFarBelowTheSoundCountsAsSilence() {
        val samples = ShortArray(5000) { 300 }
        for (frame in 2000 until 3000) samples[frame] = 20000

        val range = PcmAudio(mono, samples).audibleRange()

        assertEquals(2.seconds - SilenceLeadIn, range.start)
        assertEquals(3.seconds + SilenceTail, range.end)
    }

    @Test
    fun aQuietRecordingIsNotMistakenForSilence() {
        val range = audio(mono, lengthMs = 3000, from = 1000, to = 2000, level = 600).audibleRange()

        assertEquals(1.seconds - SilenceLeadIn, range.start)
        assertEquals(2.seconds + SilenceTail, range.end)
    }
}
