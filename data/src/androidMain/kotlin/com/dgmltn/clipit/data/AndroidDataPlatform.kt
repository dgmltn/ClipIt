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
import okio.source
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
        starterSounds = StarterSounds,
        openStarterSound = { fileName -> app.assets.open("starter/$fileName").source() },
    )
}

/** Bundled in the app's `assets/starter`. Where each came from is in STARTER_SOUNDS.md. */
private val StarterSounds =
    listOf(
        StarterSound("Airhorn", colorIndex = 0, fileName = "airhorn.wav"),
        StarterSound("Rimshot", colorIndex = 1, fileName = "rimshot.wav"),
        StarterSound("Applause", colorIndex = 2, fileName = "applause.wav"),
        StarterSound("Door knock", colorIndex = 3, fileName = "door_knock.wav"),
        StarterSound("Whoosh", colorIndex = 4, fileName = "whoosh.wav"),
        StarterSound("Ding", colorIndex = 5, fileName = "ding.wav"),
        StarterSound("Crickets", colorIndex = 0, fileName = "crickets.wav"),
    )

/** The parts of the data layer that only exist on Android. */
val androidDataModule: Module = module {
    single<SoundPlayer> {
        AudioTrackSoundPlayer(get(), CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))
    }
}
