package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class ClipNamesTest {
    @Test
    fun theFirstClipIsNumberOne() {
        assertEquals("Clip 1", nextClipName(emptyList()))
    }

    @Test
    fun countsOnFromTheHighestNumberOnTheBoard() {
        assertEquals("Clip 8", nextClipName(listOf("Clip 2", "Airhorn", "Clip 7")))
    }

    @Test
    fun namesThatOnlyLookNumberedAreIgnored() {
        assertEquals("Clip 1", nextClipName(listOf("Clip 3 (copy)", "My Clip 9", "Clip")))
    }
}
