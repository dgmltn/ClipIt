package com.dgmltn.clipit.board

import androidx.compose.runtime.Immutable
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.Playback
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class PadUi(
    val id: ClipId,
    val name: String,
    val colorIndex: Int,
    /** The trimmed length, as "0:03". */
    val length: String,
    val playback: Playback?,
)

@Immutable
data class BoardUiState(
    /** False until the board has been read, so an empty board is not announced too early. */
    val loaded: Boolean = false,
    val pads: ImmutableList<PadUi> = persistentListOf(),
    /** The pad whose action sheet is open. */
    val selected: PadUi? = null,
    /** The pad waiting for its delete to be confirmed. */
    val deleting: PadUi? = null,
)
