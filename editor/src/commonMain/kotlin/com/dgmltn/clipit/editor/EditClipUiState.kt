package com.dgmltn.clipit.editor

import androidx.compose.runtime.Immutable
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.TrimRange
import kotlin.time.Duration
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class EditClipUiState(
    val loaded: Boolean = false,
    val isNew: Boolean,
    val name: String = "",
    val colorIndex: Int = 0,
    val peaks: ImmutableList<Float> = persistentListOf(),
    val duration: Duration = Duration.ZERO,
    val trim: TrimRange = TrimRange.full(Duration.ZERO),
    /** The preview that is playing, for the play button and the playhead. */
    val playback: Playback? = null,
)
