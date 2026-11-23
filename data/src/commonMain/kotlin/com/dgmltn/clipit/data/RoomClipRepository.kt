package com.dgmltn.clipit.data

import com.dgmltn.clipit.data.db.ClipDao
import com.dgmltn.clipit.data.db.DraftDao
import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.ClipRepository
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.TrimRange
import com.dgmltn.clipit.domain.nextClipName
import kotlin.time.Clock
import kotlin.uuid.Uuid
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomClipRepository(
    private val clips: ClipDao,
    private val drafts: DraftDao,
    private val files: AudioFiles,
    private val audio: AudioLibrary,
    private val clock: Clock,
    private val newId: () -> ClipId = { ClipId(Uuid.random().toString()) },
) : ClipRepository {
    override fun observeClips(): Flow<List<Clip>> =
        clips.observeAll().map { all -> all.map { it.toClip(files) } }

    override suspend fun clip(id: ClipId): Clip? = clips.byId(id.value)?.toClip(files)

    override suspend fun saveDraft(
        draft: Draft,
        name: String,
        colorIndex: Int,
        trim: TrimRange,
    ): Clip {
        val peaks = audio.peaks(draft.audioPath)
        val fileName = draft.audioPath.fileName()
        files.promote(fileName)
        val clip =
            Clip(
                id = draft.id,
                name = name,
                colorIndex = colorIndex,
                audioPath = files.clip(fileName).toString(),
                format = draft.format,
                duration = draft.duration,
                trim = trim,
                peaks = peaks.toImmutableList(),
                sortIndex = clips.all().size,
                createdAt = clock.nowStorable(),
            )
        clips.upsert(clip.toEntity())
        drafts.delete(draft.id.value)
        return clip
    }

    override suspend fun update(clip: Clip) {
        clips.upsert(clip.toEntity())
    }

    override suspend fun saveAsNew(clip: Clip): Clip {
        val copy =
            clip.copy(id = newId(), sortIndex = clips.all().size, createdAt = clock.nowStorable())
        clips.upsert(copy.toEntity())
        return copy
    }

    override suspend fun duplicate(id: ClipId): Clip? {
        val original = clip(id) ?: return null
        val copy = saveAsNew(original)
        move(copy.id, original.sortIndex + 1)
        return clip(copy.id)
    }

    override suspend fun delete(id: ClipId) {
        val entity = clips.byId(id.value) ?: return
        clips.delete(entity.id)
        if (clips.countUsing(entity.audioFile) == 0) files.delete(files.clip(entity.audioFile))
        clips.setOrder(clips.all().map { it.id })
    }

    override suspend fun move(
        id: ClipId,
        toIndex: Int,
    ) {
        val order = clips.all().map { it.id }.toMutableList()
        if (!order.remove(id.value)) return
        order.add(toIndex.coerceIn(0, order.size), id.value)
        clips.setOrder(order)
    }

    override suspend fun nextName(): String = nextClipName(clips.all().map { it.name })
}
