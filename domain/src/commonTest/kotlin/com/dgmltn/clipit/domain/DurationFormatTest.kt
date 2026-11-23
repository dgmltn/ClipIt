package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class DurationFormatTest {
    @Test
    fun clockShowsMinutesAndPaddedSeconds() {
        assertEquals("0:00", Duration.ZERO.formatClock())
        assertEquals("0:07", 7.9.seconds.formatClock())
        assertEquals("1:05", 65.seconds.formatClock())
    }

    @Test
    fun clockWithTenthsCutsRatherThanRounds() {
        assertEquals("0:07.4", 7_499.milliseconds.formatClockTenths())
        assertEquals("0:01.2", 1_200.milliseconds.formatClockTenths())
        assertEquals("1:00.0", 60.seconds.formatClockTenths())
    }

    @Test
    fun aLengthIsCutToTenthsLikeTheClock() {
        assertEquals("3.6 s", 3_600.milliseconds.formatSecondsTenths())
        assertEquals("0.1 s", 160.milliseconds.formatSecondsTenths())
        assertEquals("11.9 s", 11_960.milliseconds.formatSecondsTenths())
    }

    @Test
    fun aPadLengthIsRoundedAndNeverShowsZero() {
        assertEquals("0:01", 750.milliseconds.formatPadLength())
        assertEquals("0:03", 2_800.milliseconds.formatPadLength())
        assertEquals("0:03", 3_400.milliseconds.formatPadLength())
        assertEquals("1:00", 59_600.milliseconds.formatPadLength())
    }
}
