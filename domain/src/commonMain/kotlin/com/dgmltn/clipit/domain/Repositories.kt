package com.dgmltn.clipit.domain

import kotlin.time.Duration
import kotlinx.coroutines.flow.Flow

interface ClipRepository {
    /** The board, in pad order. */
    fun observeClips(): Flow<List<Clip>>

    suspend fun clip(id: ClipId): Clip?

    /** Puts a draft on the board as the last pad. The draft is gone afterwards. */
    suspend fun saveDraft(
        draft: Draft,
        name: String,
        colorIndex: Int,
        trim: TrimRange,
    ): Clip

    /** Saves a clip's name, color and trim. */
    suspend fun update(clip: Clip)

    /** Adds [clip] as a new last pad that plays the same recording. */
    suspend fun saveAsNew(clip: Clip): Clip

    suspend fun duplicate(id: ClipId): Clip?

    suspend fun delete(id: ClipId)

    /** Moves a pad to [toIndex] in board order. */
    suspend fun move(
        id: ClipId,
        toIndex: Int,
    )

    /** The name a new clip starts with. */
    suspend fun nextName(): String
}

interface DraftRepository {
    /** Unsaved takes, newest first. */
    fun observeDrafts(): Flow<List<Draft>>

    suspend fun draft(id: ClipId): Draft?

    /** Where the recorder should write the next take. */
    fun newTake(): TakeTarget

    /** Opens the recording at [target] for writing. */
    fun openTake(
        target: TakeTarget,
        format: AudioFormat,
    ): TakeSink

    /** Records that the take at [target] finished. Null when nothing was captured. */
    suspend fun finishTake(
        target: TakeTarget,
        format: AudioFormat,
        duration: Duration,
        source: CaptureSource,
    ): Draft?

    /** Deletes a draft and its recording. */
    suspend fun discard(id: ClipId)
}

data class TakeTarget(
    val id: ClipId,
    val audioPath: String,
)

/** Receives a take's PCM as it is captured. Closing it completes the recording on disk. */
interface TakeSink : AutoCloseable {
    fun write(
        samples: ShortArray,
        count: Int,
    )
}

/** Reads recordings back, for waveforms and playback. */
interface AudioLibrary {
    suspend fun audio(audioPath: String): PcmAudio

    suspend fun peaks(audioPath: String): List<Float>

    /** The recording without its leading and trailing silence. */
    suspend fun audibleRange(audioPath: String): TrimRange
}

interface RecorderSettings {
    val lastSource: Flow<CaptureSource>
    /** Whether the user has been asked, once, to allow the floating control over other apps. */
    val floatingControlOffered: Flow<Boolean>
    val floatingControlPosition: Flow<OverlayPosition?>

    suspend fun setLastSource(source: CaptureSource)

    suspend fun setFloatingControlOffered()

    suspend fun setFloatingControlPosition(position: OverlayPosition)
}

/** Where the floating control was left, in screen pixels. */
data class OverlayPosition(
    val x: Int,
    val y: Int,
)
