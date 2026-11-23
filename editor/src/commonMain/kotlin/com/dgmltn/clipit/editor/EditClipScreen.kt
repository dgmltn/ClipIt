package com.dgmltn.clipit.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dgmltn.clipit.design.ClipItColors
import com.dgmltn.clipit.design.ClipItIcon
import com.dgmltn.clipit.design.ClipItPreview
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.design.ConfirmDialog
import com.dgmltn.clipit.design.PillButton
import com.dgmltn.clipit.design.PillButtonStyle
import com.dgmltn.clipit.design.ScreenHeader
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.formatClockTenths
import com.dgmltn.clipit.domain.formatSecondsTenths
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Trim, name and color a clip. [onBack] leaves an existing clip unchanged; [onFinish] follows a
 * save or a discard.
 */
@Composable
fun EditClipScreen(
    target: EditTarget,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditClipViewModel = koinViewModel(parameters = { parametersOf(target) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnFinished by rememberUpdatedState(onFinish)
    LaunchedEffect(viewModel) { viewModel.finished.collect { currentOnFinished() } }
    var confirmingDiscard by rememberSaveable { mutableStateOf(false) }
    // Leaving a new recording always asks first: there is nowhere else to find it again.
    BackHandler(enabled = state.isNew) { confirmingDiscard = true }
    EditClipContent(
        state = state,
        onNavigate = { if (state.isNew) confirmingDiscard = true else onBack() },
        onTrimStartChange = viewModel::onTrimStartChange,
        onTrimEndChange = viewModel::onTrimEndChange,
        onTogglePreview = viewModel::onTogglePreview,
        onResetTrim = viewModel::onResetTrim,
        onNameChange = viewModel::onNameChange,
        onColorChange = viewModel::onColorChange,
        onSave = viewModel::onSave,
        onSaveAsNew = viewModel::onSaveAsNew,
        modifier = modifier,
    )
    if (confirmingDiscard) {
        ConfirmDialog(
            title = "Discard this clip?",
            body = "The recording will be deleted and can't be recovered.",
            dismiss = "Keep editing",
            confirm = "Discard",
            onDismiss = { confirmingDiscard = false },
            onConfirm = {
                confirmingDiscard = false
                viewModel.onDiscard()
            },
        )
    }
}

@Composable
fun EditClipContent(
    state: EditClipUiState,
    onNavigate: () -> Unit,
    onTrimStartChange: (Duration) -> Unit,
    onTrimEndChange: (Duration) -> Unit,
    onTogglePreview: () -> Unit,
    onResetTrim: () -> Unit,
    onNameChange: (String) -> Unit,
    onColorChange: (Int) -> Unit,
    onSave: () -> Unit,
    onSaveAsNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(ClipItColors.Background)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
    ) {
        if (state.isNew) {
            ScreenHeader("Edit clip", ClipItIcon.Close, "Discard clip", onNavigate)
        } else {
            ScreenHeader("Edit clip", ClipItIcon.Back, "Back to board", onNavigate)
        }
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            ) {
                TrimSection(state, onTrimStartChange, onTrimEndChange)
                PreviewRow(playing = state.playback != null, onTogglePreview, onResetTrim)
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    NameField(state.name, onNameChange)
                    ColorSwatches(selected = state.colorIndex, onSelect = onColorChange)
                    SaveButtons(isNew = state.isNew, onSave = onSave, onSaveAsNew = onSaveAsNew)
                }
            }
        }
    }
}

@Composable
private fun TrimSection(
    state: EditClipUiState,
    onTrimStartChange: (Duration) -> Unit,
    onTrimEndChange: (Duration) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TrimWaveform(
            peaks = state.peaks,
            duration = state.duration,
            trim = state.trim,
            accent = ClipItColors.pad(state.colorIndex),
            playback = state.playback,
            onTrimStartChange = onTrimStartChange,
            onTrimEndChange = onTrimEndChange,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrimPoint("In", state.trim.start)
            Text(
                text = state.trim.length.formatSecondsTenths(),
                modifier =
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(ClipItColors.Selected)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                style = ClipItTheme.typography.bodyStrong,
                color = ClipItColors.Text,
            )
            TrimPoint("Out", state.trim.end)
        }
    }
}

@Composable
private fun TrimPoint(
    label: String,
    position: Duration,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = ClipItTheme.typography.body, color = ClipItColors.TextMuted)
        Text(
            position.formatClockTenths(),
            style = ClipItTheme.typography.bodyStrong,
            color = ClipItColors.Text,
        )
    }
}

@Composable
private fun PreviewRow(
    playing: Boolean,
    onTogglePreview: () -> Unit,
    onResetTrim: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val label = if (playing) "Stop preview" else "Preview trimmed clip"
        Box(
            modifier =
                Modifier.size(56.dp)
                    .clip(CircleShape)
                    .background(ClipItColors.Text)
                    .clickable(onClickLabel = label, role = Role.Button, onClick = onTogglePreview),
            contentAlignment = Alignment.Center,
        ) {
            val icon = if (playing) ClipItIcon.Pause else ClipItIcon.Play
            icon(contentDescription = label, tint = ClipItColors.Background)
        }
        PillButton(
            text = "Reset trim",
            onClick = onResetTrim,
            style = PillButtonStyle.Secondary,
            textStyle = ClipItTheme.typography.label,
        )
    }
}

@Composable
private fun NameField(
    name: String,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Name",
            modifier = Modifier.padding(start = 4.dp),
            style = ClipItTheme.typography.captionStrong,
            color = ClipItColors.TextMuted,
        )
        BasicTextField(
            value = name,
            onValueChange = onNameChange,
            modifier =
                Modifier.fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ClipItColors.Surface)
                    .semantics { contentDescription = "Name" },
            textStyle = ClipItTheme.typography.field.copy(color = ClipItColors.Text),
            singleLine = true,
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            cursorBrush = SolidColor(ClipItColors.Text),
            decorationBox = { field ->
                Box(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    field()
                }
            },
        )
    }
}

@Composable
private fun SaveButtons(
    isNew: Boolean,
    onSave: () -> Unit,
    onSaveAsNew: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillButton(
            text = if (isNew) "Save to board" else "Save changes",
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!isNew) {
            PillButton(
                text = "Save as new clip",
                onClick = onSaveAsNew,
                modifier = Modifier.fillMaxWidth(),
                style = PillButtonStyle.Secondary,
                textStyle =
                    ClipItTheme.typography.rowTitle.copy(
                        fontSize = ClipItTheme.typography.buttonSmall.fontSize
                    ),
            )
        }
    }
}

@Composable
private fun PreviewEditClip(state: EditClipUiState) {
    ClipItPreview(padding = 0.dp) {
        EditClipContent(
            state = state,
            onNavigate = {},
            onTrimStartChange = {},
            onTrimEndChange = {},
            onTogglePreview = {},
            onResetTrim = {},
            onNameChange = {},
            onColorChange = {},
            onSave = {},
            onSaveAsNew = {},
        )
    }
}

private val PreviewState =
    EditClipUiState(
        loaded = true,
        isNew = true,
        name = "Clip 1",
        colorIndex = 0,
        peaks = PreviewPeaks,
        duration = 6.seconds,
        trim = TrimRange(1200.milliseconds, 4800.milliseconds),
    )

@Preview
@Composable
private fun Preview_EditClipContent_NewRecording() {
    PreviewEditClip(PreviewState)
}

@Preview
@Composable
private fun Preview_EditClipContent_Existing() {
    PreviewEditClip(PreviewState.copy(isNew = false, name = "Airhorn"))
}

@Preview
@Composable
private fun Preview_EditClipContent_Loading() {
    PreviewEditClip(EditClipUiState(isNew = true))
}
