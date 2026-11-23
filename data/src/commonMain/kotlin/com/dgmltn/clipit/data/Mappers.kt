package com.dgmltn.clipit.data

import com.dgmltn.clipit.data.db.ClipEntity
import com.dgmltn.clipit.data.db.DraftEntity
import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.Clip
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.TrimRange
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant
import kotlinx.collections.immutable.toImmutableList
import okio.Path.Companion.toPath

internal fun ClipEntity.toClip(files: AudioFiles): Clip =
    Clip(
        id = ClipId(id),
        name = name,
        colorIndex = colorIndex,
        audioPath = files.clip(audioFile).toString(),
        format = AudioFormat(sampleRate = sampleRate, channels = channels),
        duration = durationMs.milliseconds,
        trim = TrimRange(start = inMs.milliseconds, end = outMs.milliseconds),
        peaks = peaks.split(',').mapNotNull(String::toFloatOrNull).toImmutableList(),
        sortIndex = sortIndex,
        createdAt = Instant.fromEpochMilliseconds(createdAt),
    )

internal fun Clip.toEntity(): ClipEntity =
    ClipEntity(
        id = id.value,
        name = name,
        colorIndex = colorIndex,
        audioFile = audioPath.fileName(),
        sampleRate = format.sampleRate,
        channels = format.channels,
        durationMs = duration.inWholeMilliseconds,
        inMs = trim.start.inWholeMilliseconds,
        outMs = trim.end.inWholeMilliseconds,
        peaks = peaks.joinToString(","),
        sortIndex = sortIndex,
        createdAt = createdAt.toEpochMilliseconds(),
    )

internal fun DraftEntity.toDraft(files: AudioFiles): Draft =
    Draft(
        id = ClipId(id),
        audioPath = files.draft(audioFile).toString(),
        format = AudioFormat(sampleRate = sampleRate, channels = channels),
        duration = durationMs.milliseconds,
        source = if (source == SourceMic) CaptureSource.Mic else CaptureSource.Device,
        createdAt = Instant.fromEpochMilliseconds(createdAt),
    )

internal fun CaptureSource.storedName(): String =
    when (this) {
        CaptureSource.Device -> SourceDevice
        CaptureSource.Mic -> SourceMic
    }

/** The current time at the precision the database keeps, so a saved value reads back equal. */
internal fun Clock.nowStorable(): Instant =
    Instant.fromEpochMilliseconds(now().toEpochMilliseconds())

internal fun String.fileName(): String = toPath().name

private const val SourceDevice = "device"
private const val SourceMic = "mic"
