package com.dgmltn.clipit.data

import android.media.AudioAttributes
import android.media.AudioFormat as PlatformAudioFormat
import android.media.AudioTrack
import android.util.LruCache
import com.dgmltn.clipit.domain.AudioLibrary
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.PcmAudio
import com.dgmltn.clipit.domain.Playback
import com.dgmltn.clipit.domain.SoundPlayer
import com.dgmltn.clipit.domain.TrimRange
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** About a minute and a half of stereo audio kept decoded, so a pad replays without a reload. */
private const val CachedSamples = 8_000_000

/**
 * Plays each sound from memory on its own [AudioTrack], which is what lets pads overlap and
 * start without a decoder's delay. [scope] must run on the main thread.
 */
class AudioTrackSoundPlayer(
    private val audio: AudioLibrary,
    private val scope: CoroutineScope,
) : SoundPlayer {
    private val mutablePlaying = MutableStateFlow<PersistentMap<ClipId, Playback>>(persistentMapOf())
    private val jobs = mutableMapOf<ClipId, Job>()
    private val loops = mutableMapOf<ClipId, CompletableDeferred<Unit>>()
    private val cache =
        object : LruCache<String, PcmAudio>(CachedSamples) {
            override fun sizeOf(
                key: String,
                value: PcmAudio,
            ): Int = value.samples.size
        }

    override val playing: StateFlow<ImmutableMap<ClipId, Playback>> = mutablePlaying

    override fun play(
        id: ClipId,
        audioPath: String,
        trim: TrimRange,
        loop: Boolean,
    ) {
        stop(id)
        val loopEnded = CompletableDeferred<Unit>()
        loops[id] = loopEnded
        jobs[id] = scope.launch {
            val pcm = cache[audioPath] ?: audio.audio(audioPath).also { cache.put(audioPath, it) }
            val from = pcm.frameAt(trim.start)
            val frames = pcm.frameAt(trim.end) - from
            if (frames <= 0) return@launch
            val track = staticTrack(pcm, from, frames)
            val length = (frames.toDouble() / pcm.format.sampleRate).seconds
            var shown: Playback? = null
            fun show(playback: Playback) {
                shown = playback
                mutablePlaying.update { it.put(id, playback) }
            }
            try {
                if (loop) track.setLoopPoints(0, frames, -1)
                track.play()
                show(Playback(TimeSource.Monotonic.markNow(), length, looping = loop))
                if (loop) {
                    loopEnded.await()
                    // The track keeps looping; it is released when this pass reaches its end.
                    val position = shown?.position() ?: Duration.ZERO
                    show(Playback(TimeSource.Monotonic.markNow() - position, length))
                    delay(length - position)
                } else {
                    delay(length)
                }
            } finally {
                track.release()
                // A restart of the same sound has already put its own playback in place.
                mutablePlaying.update { if (it[id] === shown) it.remove(id) else it }
            }
        }
    }

    override fun endLoop(id: ClipId) {
        loops[id]?.complete(Unit)
    }

    override fun stop(id: ClipId) {
        loops.remove(id)
        jobs.remove(id)?.cancel()
    }

    override fun stopAll() {
        jobs.values.forEach(Job::cancel)
        jobs.clear()
        loops.clear()
    }

    private fun staticTrack(
        pcm: PcmAudio,
        fromFrame: Int,
        frames: Int,
    ): AudioTrack {
        val channels = pcm.format.channels
        val sampleCount = frames * channels
        val track =
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    PlatformAudioFormat.Builder()
                        .setEncoding(PlatformAudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(pcm.format.sampleRate)
                        .setChannelMask(
                            if (channels == 1) PlatformAudioFormat.CHANNEL_OUT_MONO
                            else PlatformAudioFormat.CHANNEL_OUT_STEREO
                        )
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(sampleCount * Short.SIZE_BYTES)
                .build()
        track.write(pcm.samples, fromFrame * channels, sampleCount)
        return track
    }
}
