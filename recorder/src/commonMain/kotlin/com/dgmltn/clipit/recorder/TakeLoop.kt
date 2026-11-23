package com.dgmltn.clipit.recorder

import com.dgmltn.clipit.domain.AudioFormat
import com.dgmltn.clipit.domain.TakeSink
import com.dgmltn.clipit.domain.levelOf
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/** Meter updates per second: one for each chunk of PCM read. */
private const val ChunksPerSecond = 20

/**
 * Copies PCM from [reader] to [sink] until the input ends, the coroutine is cancelled, or the take
 * reaches [maxLength]. Returns the length of what was written.
 */
suspend fun recordTake(
    reader: PcmReader,
    sink: TakeSink,
    format: AudioFormat,
    maxLength: Duration,
    onProgress: (elapsed: Duration, level: Float) -> Unit,
): Duration {
    val buffer = ShortArray(format.sampleRate / ChunksPerSecond * format.channels)
    val maxFrames = (maxLength.inWholeMilliseconds * format.sampleRate / 1000)
    var frames = 0L
    while (currentCoroutineContext().isActive && frames < maxFrames) {
        val read = reader.read(buffer)
        if (read <= 0) break
        val kept = minOf(read.toLong(), (maxFrames - frames) * format.channels).toInt()
        sink.write(buffer, kept)
        frames += kept / format.channels
        onProgress(format.durationOf(frames), levelOf(buffer, kept))
    }
    return format.durationOf(frames)
}

private fun AudioFormat.durationOf(frames: Long): Duration =
    (frames.toDouble() / sampleRate).seconds
