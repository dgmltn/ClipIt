package com.dgmltn.clipit.recorder

import android.media.AudioRecord
import co.touchlab.kermit.Logger
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.LevelWindow
import com.dgmltn.clipit.domain.MaxTakeLength
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderState
import kotlin.time.Duration
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Records clips from whichever input the capture session supplies. [CaptureService] opens and
 * closes the session; everything else is driven through [Recorder]. Call it from the main thread.
 */
class RecorderEngine(
    private val drafts: DraftRepository,
    private val scope: CoroutineScope,
) : Recorder {
    private val logger = Logger.withTag("RecorderEngine")
    private val mutableState = MutableStateFlow<RecorderState>(RecorderState.Inactive)
    private val mutableFinishedTakes = MutableSharedFlow<Draft>(extraBufferCapacity = 8)

    @Volatile private var session: Session? = null
    @Volatile private var take: Take? = null

    override val state: StateFlow<RecorderState> = mutableState.asStateFlow()
    override val finishedTakes: SharedFlow<Draft> = mutableFinishedTakes.asSharedFlow()

    private class Session(
        val source: CaptureSource,
        val input: CaptureInput,
    )

    private class Take(
        val record: AudioRecord,
    ) {
        @Volatile var discarded = false
    }

    fun openSession(
        source: CaptureSource,
        input: CaptureInput,
    ) {
        session = Session(source, input)
        mutableState.value = RecorderState.Ready(source)
    }

    override fun startClip() {
        val session = session ?: return
        if (take != null) return
        val record =
            runCatching { session.input.open().also { it.startRecording() } }
                .onFailure { logger.e(it) { "Could not open the ${session.source} input" } }
                .getOrNull()
        if (record == null || record.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
            record?.release()
            return
        }
        val take = Take(record)
        this.take = take
        mutableState.value = RecorderState.Recording(session.source, Duration.ZERO, persistentListOf())
        scope.launch {
            val draft = record(session, take)
            take.record.release()
            if (this@RecorderEngine.take === take) this@RecorderEngine.take = null
            mutableState.value =
                if (this@RecorderEngine.session === session) RecorderState.Ready(session.source)
                else RecorderState.Inactive
            if (draft != null) mutableFinishedTakes.emit(draft)
        }
    }

    private suspend fun record(
        session: Session,
        take: Take,
    ): Draft? {
        val target = drafts.newTake()
        val format = session.input.format
        val levels = LevelWindow()
        val length =
            runCatching {
                    drafts.openTake(target, format).use { sink ->
                        recordTake(
                            reader = { buffer -> take.record.read(buffer, 0, buffer.size) },
                            sink = sink,
                            format = format,
                            maxLength = MaxTakeLength,
                        ) { elapsed, level ->
                            mutableState.value =
                                RecorderState.Recording(session.source, elapsed, levels.add(level))
                        }
                    }
                }
                .onFailure { logger.e(it) { "The take ended with an error" } }
                .getOrDefault(Duration.ZERO)
        val kept = if (take.discarded) Duration.ZERO else length
        return drafts.finishTake(target, format, kept, session.source)
    }

    override fun stopClip() {
        // Stopping the input ends the pending read, which lets the take finish its file.
        take?.record?.let { runCatching { it.stop() } }
    }

    override fun discardClip() {
        take?.discarded = true
        stopClip()
    }

    override fun endSession() {
        session = null
        if (take == null) mutableState.value = RecorderState.Inactive else stopClip()
    }
}
