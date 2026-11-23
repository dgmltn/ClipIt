package com.dgmltn.clipit.recorder

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat as PlatformAudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import com.dgmltn.clipit.domain.AudioFormat

private const val SampleRate = 44_100

/** Somewhere to record from: a fresh [AudioRecord] is opened for every clip. */
class CaptureInput(
    val format: AudioFormat,
    val open: () -> AudioRecord,
)

/** What other apps are playing, for as long as [projection] stays alive. */
@SuppressLint("MissingPermission")
fun playbackCaptureInput(projection: MediaProjection): CaptureInput =
    CaptureInput(AudioFormat(sampleRate = SampleRate, channels = 2)) {
        val config =
            AudioPlaybackCaptureConfiguration.Builder(projection)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .build()
        AudioRecord.Builder()
            .setAudioFormat(pcm16(PlatformAudioFormat.CHANNEL_IN_STEREO))
            .setBufferSizeInBytes(bufferSize(PlatformAudioFormat.CHANNEL_IN_STEREO))
            .setAudioPlaybackCaptureConfig(config)
            .build()
    }

@SuppressLint("MissingPermission")
fun micInput(): CaptureInput =
    CaptureInput(AudioFormat(sampleRate = SampleRate, channels = 1)) {
        AudioRecord.Builder()
            .setAudioSource(MediaRecorder.AudioSource.MIC)
            .setAudioFormat(pcm16(PlatformAudioFormat.CHANNEL_IN_MONO))
            .setBufferSizeInBytes(bufferSize(PlatformAudioFormat.CHANNEL_IN_MONO))
            .build()
    }

private fun pcm16(channelMask: Int): PlatformAudioFormat =
    PlatformAudioFormat.Builder()
        .setEncoding(PlatformAudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(SampleRate)
        .setChannelMask(channelMask)
        .build()

/** Four times the minimum, so a slow disk write does not overrun the capture buffer. */
private fun bufferSize(channelMask: Int): Int =
    AudioRecord.getMinBufferSize(SampleRate, channelMask, PlatformAudioFormat.ENCODING_PCM_16BIT) * 4
