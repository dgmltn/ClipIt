package com.dgmltn.clipit.data

import com.dgmltn.clipit.data.db.DraftDao
import com.dgmltn.clipit.data.db.DraftEntity
import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.TakeSink
import com.dgmltn.clipit.domain.TakeTarget
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okio.Path.Companion.toPath

class RoomDraftRepository(
    private val drafts: DraftDao,
    private val files: AudioFiles,
    private val clock: Clock,
    private val newId: () -> ClipId = { ClipId(Uuid.random().toString()) },
) : DraftRepository {
    override fun observeDrafts(): Flow<List<Draft>> =
        drafts.observeAll().map { all -> all.map { it.toDraft(files) } }

    override suspend fun draft(id: ClipId): Draft? = drafts.byId(id.value)?.toDraft(files)

    override fun newTake(): TakeTarget {
        val id = newId()
        return TakeTarget(id = id, audioPath = files.draft("${id.value}.wav").toString())
    }

    override fun openTake(
        target: TakeTarget,
        format: AudioFormat,
    ): TakeSink = WavWriter(files.fileSystem, target.audioPath.toPath(), format)

    override suspend fun finishTake(
        target: TakeTarget,
        format: AudioFormat,
        duration: Duration,
        source: CaptureSource,
    ): Draft? {
        if (duration <= Duration.ZERO) {
            files.delete(target.audioPath.toPath())
            return null
        }
        val entity =
            DraftEntity(
                id = target.id.value,
                audioFile = target.audioPath.fileName(),
                sampleRate = format.sampleRate,
                channels = format.channels,
                durationMs = duration.inWholeMilliseconds,
                source = source.storedName(),
                createdAt = clock.now().toEpochMilliseconds(),
            )
        drafts.upsert(entity)
        return entity.toDraft(files)
    }

    override suspend fun discard(id: ClipId) {
        val entity = drafts.byId(id.value) ?: return
        drafts.delete(entity.id)
        files.delete(files.draft(entity.audioFile))
    }
}
