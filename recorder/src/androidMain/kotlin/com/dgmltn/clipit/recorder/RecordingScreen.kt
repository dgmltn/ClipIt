package com.dgmltn.clipit.recorder

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.design.FloatingControlRow
import com.dgmltn.clipit.design.ScreenHeader
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.formatClockTenths
import kotlin.time.Duration.Companion.milliseconds
import org.koin.compose.viewmodel.koinViewModel

/**
 * The take in progress. [onClose] returns to the board, which is also what happens when the take
 * ends: a take that was kept is then opened for editing from there.
 */
@Composable
fun RecordingScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecordingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val currentOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(state.recording) { if (!state.recording) currentOnClose() }
    val leave = {
        viewModel.onLeave()
        onClose()
    }
    BackHandler(onBack = leave)
    RecordingContent(
        state =
            state.copy(
                floatingControl = state.floatingControl && Settings.canDrawOverlays(context)
            ),
        onBack = leave,
        onFloatingControlChange = rememberFloatingControlToggle(viewModel::onFloatingControlChange),
        onDiscard = viewModel::onDiscard,
        onStop = viewModel::onStop,
        modifier = modifier,
    )
}

@Composable
fun RecordingContent(
    state: RecordingUiState,
    onBack: () -> Unit,
    onFloatingControlChange: (Boolean) -> Unit,
    onDiscard: () -> Unit,
    onStop: () -> Unit,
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
        ScreenHeader("Recording", ClipItIcon.Back, "Back to board", onBack)
        Column(
            modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(ClipItColors.Coral))
                    Text(
                        text =
                            when (state.source) {
                                CaptureSource.Device -> "Capturing device audio"
                                CaptureSource.Mic -> "Recording microphone"
                            },
                        style = ClipItTheme.typography.label,
                        color = ClipItColors.TextMuted,
                    )
                }
                Text(
                    state.elapsed.formatClockTenths(),
                    style = ClipItTheme.typography.timer,
                    color = ClipItColors.Text,
                )
                // Gives up height first when the screen is short.
                LevelMeter(state.levels, modifier = Modifier.weight(1f, fill = false).height(160.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                FloatingControlRow(state.floatingControl, onFloatingControlChange)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier.size(56.dp)
                                .clip(CircleShape)
                                .background(ClipItColors.Surface)
                                .clickable(
                                    onClickLabel = "Discard recording",
                                    role = Role.Button,
                                    onClick = onDiscard,
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClipItIcon.Close(
                            contentDescription = "Discard recording",
                            tint = ClipItColors.Text,
                        )
                    }
                    Box(
                        modifier =
                            Modifier.size(88.dp)
                                .clip(CircleShape)
                                .background(ClipItColors.Coral)
                                .clickable(
                                    onClickLabel = "Stop and edit clip",
                                    role = Role.Button,
                                    onClick = onStop,
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        ClipItIcon.Stop(
                            modifier = Modifier.size(32.dp),
                            contentDescription = "Stop and edit clip",
                            tint = ClipItColors.Background,
                        )
                    }
                    Spacer(Modifier.size(56.dp))
                }
            }
        }
    }
}

@Preview
@Composable
private fun Preview_RecordingContent_DeviceAudio() {
    ClipItPreview(padding = 0.dp) {
        RecordingContent(
            state =
                RecordingUiState(
                    source = CaptureSource.Device,
                    elapsed = 7_400.milliseconds,
                    floatingControl = true,
                ),
            onBack = {},
            onFloatingControlChange = {},
            onDiscard = {},
            onStop = {},
        )
    }
}

@Preview
@Composable
private fun Preview_RecordingContent_Microphone() {
    ClipItPreview(padding = 0.dp) {
        RecordingContent(
            state = RecordingUiState(source = CaptureSource.Mic, elapsed = 61_000.milliseconds),
            onBack = {},
            onFloatingControlChange = {},
            onDiscard = {},
            onStop = {},
        )
    }
}
