package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource

class PlaybackTest {
    private val time = TestTimeSource()

    @Test
    fun progressRunsFromStartToEndAndStaysThere() {
        val playback = Playback(time.markNow(), 2.seconds)

        assertEquals(0f, playback.progress())
        time += 500.milliseconds
        assertEquals(0.25f, playback.progress())
        time += 5.seconds
        assertEquals(1f, playback.progress())
    }

    @Test
    fun aLoopingSoundStartsOverAtTheEnd() {
        val playback = Playback(time.markNow(), 2.seconds, looping = true)

        time += 2500.milliseconds

        assertEquals(0.25f, playback.progress())
        assertEquals(500.milliseconds, playback.position())
    }
}
