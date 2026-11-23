package com.dgmltn.clipit.recorder

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.design.FloatingControlRow
import com.dgmltn.clipit.design.PillButton
import com.dgmltn.clipit.design.PillButtonStyle
import com.dgmltn.clipit.design.ScreenHeader
import com.dgmltn.clipit.domain.CaptureSource
import org.koin.compose.viewmodel.koinViewModel

/** Choose what to record from, then start. [onStart] runs once a take is under way. */
@Composable
fun NewClipScreen(
    onBack: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewClipViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnStart by rememberUpdatedState(onStart)
    val currentSource by rememberUpdatedState(state.source)

    fun begin(consent: ProjectionConsent?) {
        CaptureService.start(context, currentSource, consent)
        currentOnStart()
    }
    val projection =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val data = result.data
            if (result.resultCode == Activity.RESULT_OK && data != null) {
                begin(ProjectionConsent(result.resultCode, data))
            }
        }
    fun open() {
        when (currentSource) {
            CaptureSource.Device -> projection.launch(context.captureConsentIntent())
            CaptureSource.Mic -> begin(consent = null)
        }
    }
    val permissions =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            if (context.canRecordAudio()) open()
        }

    NewClipContent(
        state =
            state.copy(
                floatingControl = state.floatingControl && Settings.canDrawOverlays(context)
            ),
        onBack = onBack,
        onSourceChange = viewModel::onSourceChange,
        onFloatingControlChange = rememberFloatingControlToggle(viewModel::onFloatingControlChange),
        onStartCapture = {
            when {
                viewModel.startInOpenSession(state.source) -> onStart()
                context.canRecordAudio() -> open()
                else -> permissions.launch(RecordingPermissions)
            }
        },
        modifier = modifier,
    )
}

private val RecordingPermissions =
    buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        .toTypedArray()

private fun Context.canRecordAudio(): Boolean =
    checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

private fun Context.captureConsentIntent() =
    getSystemService(MediaProjectionManager::class.java).let { manager ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // Leaves out "share one app", which would only capture that app's audio.
            manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
        } else {
            manager.createScreenCaptureIntent()
        }
    }

@Composable
fun NewClipContent(
    state: NewClipUiState,
    onBack: () -> Unit,
    onSourceChange: (CaptureSource) -> Unit,
    onFloatingControlChange: (Boolean) -> Unit,
    onStartCapture: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(ClipItColors.Background)
                .statusBarsPadding()
                .navigationBarsPadding()
    ) {
        ScreenHeader("New clip", ClipItIcon.Back, "Back to board", onBack)
        Column(
            modifier =
                Modifier.fillMaxSize().padding(start = 16.dp, top = 28.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Record from",
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
                    style = ClipItTheme.typography.label,
                    color = ClipItColors.TextMuted,
                )
                Column(
                    modifier = Modifier.selectableGroup(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SourceCard(
                        icon = ClipItIcon.Speaker,
                        title = "Device audio",
                        description = "Whatever is playing in other apps",
                        selected = state.source == CaptureSource.Device,
                        onSelect = { onSourceChange(CaptureSource.Device) },
                    )
                    SourceCard(
                        icon = ClipItIcon.Microphone,
                        title = "Microphone",
                        description = "Your voice or the room",
                        selected = state.source == CaptureSource.Mic,
                        onSelect = { onSourceChange(CaptureSource.Mic) },
                    )
                }
                Text(
                    "Android will ask permission to capture audio from other apps. Some apps block it.",
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp, end = 8.dp),
                    style = ClipItTheme.typography.caption,
                    color = ClipItColors.TextMuted,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                FloatingControlRow(state.floatingControl, onFloatingControlChange)
                PillButton(
                    text = "Start capture",
                    onClick = onStartCapture,
                    modifier = Modifier.fillMaxWidth(),
                    style = PillButtonStyle.Record,
                    leading = {
                        Box(
                            modifier =
                                Modifier.size(14.dp)
                                    .clip(CircleShape)
                                    .background(ClipItColors.Background)
                        )
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview_NewClipContent_DeviceAudio() {
    ClipItPreview(padding = 0.dp) {
        NewClipContent(
            state = NewClipUiState(CaptureSource.Device, floatingControl = true),
            onBack = {},
            onSourceChange = {},
            onFloatingControlChange = {},
            onStartCapture = {},
        )
    }
}

@Preview
@Composable
private fun Preview_NewClipContent_Microphone() {
    ClipItPreview(padding = 0.dp) {
        NewClipContent(
            state = NewClipUiState(CaptureSource.Mic, floatingControl = false),
            onBack = {},
            onSourceChange = {},
            onFloatingControlChange = {},
            onStartCapture = {},
        )
    }
}
