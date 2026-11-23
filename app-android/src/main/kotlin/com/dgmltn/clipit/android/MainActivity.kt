package com.dgmltn.clipit.android

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dgmltn.clipit.app.ClipItApp
import com.dgmltn.clipit.domain.DraftInbox
import com.dgmltn.clipit.recorder.draftIdOf
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val draftInbox: DraftInbox by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // A recreated activity still holds the intent it was launched with.
        if (savedInstanceState == null) deliver(intent)
        setContent { ClipItApp() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deliver(intent)
    }

    private fun deliver(intent: Intent) {
        draftIdOf(intent)?.let { draftInbox.pending.value = it }
    }
}
