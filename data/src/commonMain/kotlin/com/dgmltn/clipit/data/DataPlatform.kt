package com.dgmltn.clipit.data

import androidx.room3.RoomDatabase
import com.dgmltn.clipit.data.db.ClipItDb
import okio.FileSystem
import okio.Path

/** What the data layer needs from the platform it runs on. */
class DataPlatform(
    val database: RoomDatabase.Builder<ClipItDb>,
    val audioRoot: Path,
    val settingsFile: Path,
    val fileSystem: FileSystem,
)
