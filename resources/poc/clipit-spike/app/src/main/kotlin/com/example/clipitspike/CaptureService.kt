package com.example.clipitspike

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioPlaybackCaptureConfiguration
import android.media.AudioRecord
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import java.io.File
import kotlin.math.abs
import kotlin.math.log10
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val SAMPLE_RATE = 44_100
private const val CHANNELS = 2
private const val CHUNK_FRAMES = SAMPLE_RATE / 20
private const val NOTIFICATION_ID = 1
private const val CHANNEL_ID = "capture"

class CaptureService : Service() {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private var projection: MediaProjection? = null
  private var record: AudioRecord? = null
  private var captureJob: Job? = null

  private val projectionCallback =
    object : MediaProjection.Callback() {
      override fun onStop() {
        SpikeState.log("MediaProjection.onStop: the system ended the projection")
        stopCapture()
      }
    }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(
    intent: Intent?,
    flags: Int,
    startId: Int,
  ): Int {
    when (intent?.action) {
      ACTION_START -> startCapture(intent)
      ACTION_STOP -> stopCapture()
    }
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    scope.cancel()
    super.onDestroy()
  }

  private fun startCapture(intent: Intent) {
    try {
      // The projection token is only redeemable once the service is in the foreground.
      startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
      val manager = getSystemService(MediaProjectionManager::class.java)
      val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
      val data = requireNotNull(intent.getParcelableExtra<Intent>(EXTRA_RESULT_DATA))
      val projection = checkNotNull(manager.getMediaProjection(resultCode, data)) { "No MediaProjection for the consent result" }
      this.projection = projection
      projection.registerCallback(projectionCallback, Handler(Looper.getMainLooper()))

      val record = playbackCaptureRecord(projection)
      check(record.state == AudioRecord.STATE_INITIALIZED) { "AudioRecord failed to initialize" }
      this.record = record
      record.startRecording()
      SpikeState.log(
        "Recording started: ${record.sampleRate} Hz, ${record.channelCount} ch, " +
          "buffer ${record.bufferSizeInFrames} frames",
      )
      SpikeState.setRecording(true)
      captureJob = scope.launch { record.drainTo(takeFile(this@CaptureService)) }
    } catch (e: Exception) {
      SpikeState.log("ERROR starting capture: ${e::class.simpleName}: ${e.message}")
      stopCapture()
    }
  }

  private fun playbackCaptureRecord(projection: MediaProjection): AudioRecord {
    val config =
      AudioPlaybackCaptureConfiguration.Builder(projection)
        .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
        .addMatchingUsage(AudioAttributes.USAGE_GAME)
        .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
        .build()
    val format =
      AudioFormat.Builder()
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
        .setSampleRate(SAMPLE_RATE)
        .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
        .build()
    val minBufferSize =
      AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT)
    return AudioRecord.Builder()
      .setAudioFormat(format)
      .setBufferSizeInBytes(minBufferSize * 4)
      .setAudioPlaybackCaptureConfig(config)
      .build()
  }

  private suspend fun AudioRecord.drainTo(file: File) {
    val buffer = ShortArray(CHUNK_FRAMES * CHANNELS)
    val started = TimeSource.Monotonic.markNow()
    var frames = 0L
    var takePeak = 0
    var secondPeak = 0
    var secondsLogged = 0
    WavWriter(file, SAMPLE_RATE, CHANNELS).use { wav ->
      while (currentCoroutineContext().isActive) {
        val read = read(buffer, 0, buffer.size)
        if (read <= 0) {
          if (recordingState == AudioRecord.RECORDSTATE_RECORDING) SpikeState.log("ERROR AudioRecord.read returned $read")
          break
        }
        wav.write(buffer, read)
        frames += read / CHANNELS
        secondPeak = maxOf(secondPeak, buffer.peak(read))
        if (frames >= (secondsLogged + 1L) * SAMPLE_RATE) {
          secondsLogged++
          SpikeState.log(
            "audio ${secondsLogged}s (wall ${started.elapsedNow().formatSeconds()}) peak ${secondPeak.formatLevel()}",
          )
          takePeak = maxOf(takePeak, secondPeak)
          secondPeak = 0
        }
      }
    }
    takePeak = maxOf(takePeak, secondPeak)
    val audio = (frames.toDouble() / SAMPLE_RATE).seconds
    SpikeState.log(
      "Stopped: $frames frames, audio ${audio.formatSeconds()}, wall ${started.elapsedNow().formatSeconds()}, " +
        "peak ${takePeak.formatLevel()}, file ${file.length()} bytes",
    )
  }

  private fun stopCapture() {
    val record = record
    val projection = projection
    this.record = null
    this.projection = null
    scope.launch {
      // Stopping first unblocks a pending read so the drain loop can finish the file.
      runCatching { record?.stop() }
      captureJob?.join()
      record?.release()
      projection?.unregisterCallback(projectionCallback)
      projection?.stop()
      SpikeState.setRecording(false)
      stopForeground(STOP_FOREGROUND_REMOVE)
      stopSelf()
    }
  }

  private fun notification(): Notification {
    val manager = getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(
      NotificationChannel(CHANNEL_ID, "Capture", NotificationManager.IMPORTANCE_LOW),
    )
    return Notification.Builder(this, CHANNEL_ID)
      .setContentTitle("ClipIt Spike")
      .setContentText("Capturing device audio")
      .setSmallIcon(android.R.drawable.ic_btn_speak_now)
      .setOngoing(true)
      .build()
  }

  companion object {
    const val ACTION_START = "com.example.clipitspike.START"
    const val ACTION_STOP = "com.example.clipitspike.STOP"
    const val EXTRA_RESULT_CODE = "resultCode"
    const val EXTRA_RESULT_DATA = "resultData"

    fun takeFile(context: Context): File = File(context.filesDir, "take.wav")
  }
}

private fun ShortArray.peak(count: Int): Int {
  var peak = 0
  for (i in 0 until count) peak = maxOf(peak, abs(this[i].toInt()))
  return peak
}

private fun Int.formatLevel(): String =
  if (this == 0) "0 (silent)" else "$this (${"%.1f".format(20 * log10(this / 32768.0))} dBFS)"

private fun Duration.formatSeconds(): String = "%.2fs".format(toDouble(DurationUnit.SECONDS))
