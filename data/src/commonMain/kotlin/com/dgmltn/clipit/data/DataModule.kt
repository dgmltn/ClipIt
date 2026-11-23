package com.dgmltn.clipit.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dgmltn.clipit.data.db.ClipItDb
import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.RecorderSettings
import kotlin.time.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.dsl.module

fun dataModule(platform: DataPlatform): Module = module {
    single {
        platform.database
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single { get<ClipItDb>().clipDao() }
    single { get<ClipItDb>().draftDao() }
    single { AudioFiles(platform.fileSystem, platform.audioRoot) }
    single<Clock> { Clock.System }
    single<AudioLibrary> { OkioAudioLibrary(get(), Dispatchers.IO) }
    single<ClipRepository> { RoomClipRepository(get(), get(), get(), get(), get()) }
    single<DraftRepository> { RoomDraftRepository(get(), get(), get()) }
    single { PreferenceDataStoreFactory.createWithPath { platform.settingsFile } }
    single<RecorderSettings> { DataStoreRecorderSettings(get()) }
    single { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single {
        StarterClips(
            sounds = platform.starterSounds,
            open = platform.openStarterSound,
            clips = get(),
            files = get(),
            store = get(),
            clock = get(),
        )
    }
}
