package com.example.clipitspike

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.projection.MediaProjectionConfig
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.clipitspike.ui.SpikeScreen
import com.example.clipitspike.ui.theme.ClipItSpikeTheme

class MainActivity : ComponentActivity() {
  private var player: MediaPlayer? = null

  private val requestPermissions =
    registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
      if (granted[Manifest.permission.RECORD_AUDIO] == true) {
        requestProjection()
      } else {
        SpikeState.log("ERROR RECORD_AUDIO denied")
      }
    }

  private val requestProjection =
    registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val data = result.data
      if (result.resultCode == Activity.RESULT_OK && data != null) {
        startForegroundService(
          Intent(this, CaptureService::class.java)
            .setAction(CaptureService.ACTION_START)
            .putExtra(CaptureService.EXTRA_RESULT_CODE, result.resultCode)
            .putExtra(CaptureService.EXTRA_RESULT_DATA, data),
        )
      } else {
        SpikeState.log("ERROR screen capture consent declined")
      }
    }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    if (savedInstanceState == null) runCommand(intent)
    setContent {
      val log by SpikeState.log.collectAsStateWithLifecycle()
      val recording by SpikeState.recording.collectAsStateWithLifecycle()
      ClipItSpikeTheme {
        SpikeScreen(
          log = log,
          recording = recording,
          onStart = ::start,
          onStop = ::stop,
          onPlay = ::play,
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    runCommand(intent)
  }

  override fun onDestroy() {
    player?.release()
    super.onDestroy()
  }

  /** Lets a test run drive the screen over adb: `am start --es command start`. */
  private fun runCommand(intent: Intent) {
    when (intent.getStringExtra(EXTRA_COMMAND)) {
      "start" -> start()
      "play" -> play()
    }
  }

  private fun start() {
    val permissions =
      buildList {
        add(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
      }
    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
      requestProjection()
    } else {
      requestPermissions.launch(permissions.toTypedArray())
    }
  }

  private fun requestProjection() {
    val manager = getSystemService(MediaProjectionManager::class.java)
    val intent =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        // Skips the "share one app" option, which would limit capture to that app.
        manager.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay())
      } else {
        manager.createScreenCaptureIntent()
      }
    requestProjection.launch(intent)
  }

  private fun stop() {
    startService(Intent(this, CaptureService::class.java).setAction(CaptureService.ACTION_STOP))
  }

  private fun play() {
    val file = CaptureService.takeFile(this)
    if (!file.exists()) {
      SpikeState.log("Nothing recorded yet")
      return
    }
    player?.release()
    player =
      MediaPlayer().apply {
        setDataSource(file.path)
        setOnCompletionListener { SpikeState.log("Playback finished") }
        prepare()
        start()
      }
    SpikeState.log("Playing ${file.name}")
  }

  private companion object {
    const val EXTRA_COMMAND = "command"
  }
}
