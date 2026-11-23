package com.dgmltn.clipit.recorder

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

/**
 * Wraps the "Floating control" switch so that turning it on first sends the user to Android's
 * "Display over other apps" setting when the app does not have it yet.
 */
@Composable
fun rememberFloatingControlToggle(onChange: (Boolean) -> Unit): (Boolean) -> Unit {
    val context = LocalContext.current
    val currentOnChange by rememberUpdatedState(onChange)
    val settings =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Settings.canDrawOverlays(context)) currentOnChange(true)
        }
    return { enabled ->
        if (enabled && !Settings.canDrawOverlays(context)) {
            settings.launch(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}"),
                )
            )
        } else {
            currentOnChange(enabled)
        }
    }
}
