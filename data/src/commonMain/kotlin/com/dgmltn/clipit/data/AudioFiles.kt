package com.dgmltn.clipit.data

import okio.FileSystem
import okio.Path

/** Where recordings live: drafts apart from the clips saved to the board. */
class AudioFiles(
    val fileSystem: FileSystem,
    private val root: Path,
) {
    private val clips = root / "clips"
    private val drafts = root / "drafts"

    fun draft(fileName: String): Path = drafts.also(fileSystem::createDirectories) / fileName

    fun clip(fileName: String): Path = clips.also(fileSystem::createDirectories) / fileName

    fun promote(fileName: String) {
        fileSystem.atomicMove(draft(fileName), clip(fileName))
    }

    fun delete(path: Path) {
        fileSystem.delete(path, mustExist = false)
    }
}
