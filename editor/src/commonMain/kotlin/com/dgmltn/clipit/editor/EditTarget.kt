package com.dgmltn.clipit.editor

import com.dgmltn.clipit.domain.ClipId

/** What the Edit clip screen is editing. */
sealed interface EditTarget {
    /** A take that is not on the board yet. */
    data class NewRecording(val draft: ClipId) : EditTarget

    data class Existing(val clip: ClipId) : EditTarget
}
