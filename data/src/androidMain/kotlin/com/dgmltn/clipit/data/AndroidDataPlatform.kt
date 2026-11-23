package com.dgmltn.clipit.data

import android.content.Context
import androidx.room3.Room
import com.dgmltn.clipit.data.db.ClipItDb
import com.dgmltn.clipit.domain.SoundPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.koin.core.module.Module
import org.koin.dsl.module

fun androidDataPlatform(context: Context): DataPlatform {
    val app = context.applicationContext
    return DataPlatform(
        database =
            Room.databaseBuilder<ClipItDb>(app, app.getDatabasePath("clipit.db").absolutePath),
        audioRoot = app.filesDir.toOkioPath() / "audio",
        settingsFile = app.filesDir.toOkioPath() / "settings.preferences_pb",
        fileSystem = FileSystem.SYSTEM,
    )
}

/** The parts of the data layer that only exist on Android. */
val androidDataModule: Module = module {
    single<SoundPlayer> {
        AudioTrackSoundPlayer(get(), CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
    }
}
