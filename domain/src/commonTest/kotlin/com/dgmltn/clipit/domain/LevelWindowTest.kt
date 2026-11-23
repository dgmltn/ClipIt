package com.dgmltn.clipit.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class LevelWindowTest {
    @Test
    fun keepsOnlyTheMostRecentLevels() {
        val window = LevelWindow()

        val levels = (1..50).map { window.add(it.toFloat()) }.last()

        assertEquals(LiveLevelCount, levels.size)
        assertEquals(3f, levels.first())
        assertEquals(50f, levels.last())
    }
}
