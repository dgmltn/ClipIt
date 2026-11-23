package com.dgmltn.clipit.recorder

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import co.touchlab.kermit.Logger
import com.dgmltn.clipit.domain.AppVisibility
import com.dgmltn.clipit.domain.CaptureSource
import com.dgmltn.clipit.domain.RecorderSettings
import com.dgmltn.clipit.domain.RecorderState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

/** The Android consent for capturing what other apps play. Good for one session. */
class ProjectionConsent(
    val resultCode: Int,
    val data: Intent,
)

/** Keeps a capture session alive while the app is in the background. */
class CaptureService : Service() {
    private val engine: RecorderEngine by inject()
    private val settings: RecorderSettings by inject()
    private val visibility: AppVisibility by inject()
    private val floatingControl by lazy { FloatingControlWindow(this, engine, settings, scope) }
    private val logger = Logger.withTag("CaptureService")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var projection: MediaProjection? = null
    private var session: Job? = null

    private val projectionCallback =
        object : MediaProjection.Callback() {
            override fun onStop() {
                engine.endSession()
            }
        }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        when (intent?.action) {
            ActionStart ->
                runCatching { startSession(intent) }
                    .onFailure {
                        logger.e(it) { "Could not start the capture session" }
                        engine.endSession()
                        stop()
                    }
            // Ends the take if one is running, which without the floating control ends the
            // session too; otherwise closes the idle session.
            ActionEnd ->
                if (engine.state.value is RecorderState.Recording) engine.stopClip()
                else engine.endSession()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        floatingControl.hide()
        engine.endSession()
        releaseProjection()
        scope.cancel()
        super.onDestroy()
    }

    private fun startSession(intent: Intent) {
        val source =
            if (intent.getBooleanExtra(ExtraMic, false)) CaptureSource.Mic else CaptureSource.Device
        // Android only hands over the projection once the service is in the foreground.
        startForeground(NotificationId, notification(source), source.foregroundType())
        val input =
            when (source) {
                CaptureSource.Device -> playbackCaptureInput(openProjection(intent))
                CaptureSource.Mic -> micInput()
            }
        engine.openSession(source, input)
        engine.startClip()
        session?.cancel()
        session = scope.launch {
            launch { showFloatingControlWhenUseful() }
            launch { endSessionNobodyCanUse() }
            engine.state.first { it is RecorderState.Inactive }
            stop()
        }
    }

    /** Over other apps only: inside the app the screens have their own controls. */
    private suspend fun showFloatingControlWhenUseful() {
        combine(engine.state, visibility.visible) { state, visible ->
                state !is RecorderState.Inactive && !visible && Settings.canDrawOverlays(this)
            }
            .distinctUntilChanged()
            .collect { useful -> if (useful) floatingControl.show() else floatingControl.hide() }
    }

    /**
     * A session with no take running is only worth keeping while the floating control is up to
     * start the next one. Back in the app, or without the control, it ends.
     */
    private suspend fun endSessionNobodyCanUse() {
        combine(engine.state, visibility.visible) { state, visible ->
                state is RecorderState.Ready && (visible || !Settings.canDrawOverlays(this))
            }
            .first { it }
        engine.endSession()
    }

    private fun openProjection(intent: Intent): MediaProjection {
        val manager = getSystemService(MediaProjectionManager::class.java)
        val resultCode = intent.getIntExtra(ExtraResultCode, Activity.RESULT_CANCELED)
        val data = checkNotNull(intent.getParcelableExtra<Intent>(ExtraResultData)) { "No consent" }
        val projection =
            checkNotNull(manager.getMediaProjection(resultCode, data)) { "Consent was not usable" }
        // Android 14 and later reject capture from a projection that has no callback.
        projection.registerCallback(projectionCallback, Handler(Looper.getMainLooper()))
        this.projection = projection
        return projection
    }

    private fun releaseProjection() {
        projection?.unregisterCallback(projectionCallback)
        projection?.stop()
        projection = null
    }

    private fun stop() {
        session?.cancel()
        floatingControl.hide()
        releaseProjection()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun notification(source: CaptureSource): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                ChannelId,
                getString(R.string.recorder_channel_capture),
                NotificationManager.IMPORTANCE_LOW,
            )
        )
        val text =
            when (source) {
                CaptureSource.Device -> R.string.recorder_capturing_device
                CaptureSource.Mic -> R.string.recorder_recording_mic
            }
        val openApp =
            packageManager.getLaunchIntentForPackage(packageName)?.let {
                PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE)
            }
        return Notification.Builder(this, ChannelId)
            .setContentTitle(getString(text))
            .setSmallIcon(R.drawable.ic_stat_recording)
            .setContentIntent(openApp)
            .addAction(
                Notification.Action.Builder(
                        null,
                        getString(R.string.recorder_stop),
                        PendingIntent.getService(
                            this,
                            0,
                            Intent(this, CaptureService::class.java).setAction(ActionEnd),
                            PendingIntent.FLAG_IMMUTABLE,
                        ),
                    )
                    .build()
            )
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val ActionStart = "com.dgmltn.clipit.recorder.START"
        private const val ActionEnd = "com.dgmltn.clipit.recorder.END"
        private const val ExtraMic = "mic"
        private const val ExtraResultCode = "resultCode"
        private const val ExtraResultData = "resultData"
        private const val NotificationId = 1
        private const val ChannelId = "capture"

        /**
         * Opens a capture session and starts its first clip. Call it while the app is visible.
         * [consent] is required for [CaptureSource.Device].
         */
        fun start(
            context: Context,
            source: CaptureSource,
            consent: ProjectionConsent?,
        ) {
            val intent =
                Intent(context, CaptureService::class.java)
                    .setAction(ActionStart)
                    .putExtra(ExtraMic, source == CaptureSource.Mic)
            if (consent != null) {
                intent.putExtra(ExtraResultCode, consent.resultCode)
                intent.putExtra(ExtraResultData, consent.data)
            }
            context.startForegroundService(intent)
        }
    }
}

private fun CaptureSource.foregroundType(): Int =
    when (this) {
        CaptureSource.Device -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        CaptureSource.Mic -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
    }
