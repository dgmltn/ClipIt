package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/** "0:07", for pads and the floating control. */
fun Duration.formatClock(): String {
    val seconds = inWholeSeconds
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}

/** "0:07.4", for the recording timer and trim points. */
fun Duration.formatClockTenths(): String = "${formatClock()}.${inWholeMilliseconds % 1000 / 100}"

/** "3.6 s", for the trimmed length. Cut like the clock, so the two never disagree. */
fun Duration.formatSecondsTenths(): String {
    val tenths = inWholeMilliseconds / 100
    return "${tenths / 10}.${tenths % 10} s"
}

/** A pad's length to the nearest second, as "0:03". Anything shorter than a second shows "0:01". */
fun Duration.formatPadLength(): String =
    ((inWholeMilliseconds + 500) / 1000).coerceAtLeast(1).seconds.formatClock()
