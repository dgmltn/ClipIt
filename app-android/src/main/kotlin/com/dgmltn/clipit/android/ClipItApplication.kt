package com.dgmltn.clipit.android

import android.app.Application
import com.dgmltn.clipit.app.clipItModules
import com.dgmltn.clipit.data.StarterClips
import com.dgmltn.clipit.recorder.ClipNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ClipItApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@ClipItApplication)
            modules(clipItModules(this@ClipItApplication))
        }
            .koin
        koin.get<ClipNotifier>().start()
        koin.get<CoroutineScope>().launch { koin.get<StarterClips>().addOnFirstLaunch() }
    }
}
