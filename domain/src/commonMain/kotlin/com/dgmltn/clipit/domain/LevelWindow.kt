package com.dgmltn.clipit.domain

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf

const val LiveLevelCount = 48

/** The most recent [LiveLevelCount] meter values, oldest first. */
class LevelWindow {
    private var levels: PersistentList<Float> = persistentListOf()

    fun add(level: Float): ImmutableList<Float> {
        levels = levels.add(level)
        if (levels.size > LiveLevelCount) levels = levels.removeAt(0)
        return levels
    }
}
