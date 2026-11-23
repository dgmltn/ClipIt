package com.dgmltn.clipit.data

import androidx.room3.RoomDatabase
import com.dgmltn.clipit.data.db.ClipItDb
import okio.FileSystem
import okio.Path
import okio.Source

/** What the data layer needs from the platform it runs on. */
class DataPlatform(
    val database: RoomDatabase.Builder<ClipItDb>,
    val audioRoot: Path,
    val settingsFile: Path,
    val fileSystem: FileSystem,
    /** The sounds a new install starts with, in board order. */
    val starterSounds: List<StarterSound> = emptyList(),
    val openStarterSound: (fileName: String) -> Source = { error("No starter sounds") },
)
