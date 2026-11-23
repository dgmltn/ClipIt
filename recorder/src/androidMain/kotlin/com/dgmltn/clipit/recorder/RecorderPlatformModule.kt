package com.dgmltn.clipit.recorder

import com.dgmltn.clipit.domain.AppVisibility
import com.dgmltn.clipit.domain.DraftInbox
import com.dgmltn.clipit.domain.Recorder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val recorderPlatformModule: Module = module {
    single { RecorderEngine(get(), get()) }
    single { AppVisibility() }
    single { DraftInbox() }
    single { ClipNotifier(androidContext(), get(), get(), get()) }
    single<Recorder> { get<RecorderEngine>() }
    viewModel { NewClipViewModel(settings = get(), recorder = get()) }
    viewModel { RecordingViewModel(recorder = get(), settings = get()) }
}
