package com.dgmltn.clipit.app

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** The root: the board of pads. */
@Serializable data object BoardKey : NavKey

/** The board with its pads open for editing. */
@Serializable data object BoardEditKey : NavKey

/** Choosing what to record from. */
@Serializable data object NewClipKey : NavKey

@Serializable data object RecordingKey : NavKey

/** Edit clip for a take that is not on the board yet. */
@Serializable data class EditDraftKey(val draftId: String) : NavKey

/** Edit clip for a pad. */
@Serializable data class EditClipKey(val clipId: String) : NavKey

/** Registers every key for the back stack's save and restore. */
internal val clipItNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(BoardKey::class)
            subclass(BoardEditKey::class)
            subclass(NewClipKey::class)
            subclass(RecordingKey::class)
            subclass(EditDraftKey::class)
            subclass(EditClipKey::class)
        }
    }
}
