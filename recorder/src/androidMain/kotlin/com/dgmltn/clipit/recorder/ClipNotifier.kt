package com.dgmltn.clipit.recorder

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.dgmltn.clipit.domain.AppVisibility
import com.dgmltn.clipit.domain.ClipId
import com.dgmltn.clipit.domain.Draft
import com.dgmltn.clipit.domain.DraftRepository
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.formatClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

private const val ChannelId = "clips"
private const val ExtraDraftId = "com.dgmltn.clipit.extra.DRAFT_ID"
private const val Coral = 0xFFFF6B4A.toInt()

/** The draft a "Clip recorded" notification asked the app to open, if [intent] came from one. */
fun draftIdOf(intent: Intent?): ClipId? = intent?.getStringExtra(ExtraDraftId)?.let(::ClipId)

/**
 * Posts "Clip recorded" for a take that ended while the app was out of sight, which is the only
 * way back to that draft from another app.
 */
class ClipNotifier(
    private val context: Context,
    private val recorder: Recorder,
    private val visibility: AppVisibility,
    private val scope: CoroutineScope,
) {
    fun start() {
        scope.launch {
            recorder.finishedTakes.collect { draft -> if (!visibility.visible.value) notify(draft) }
        }
    }

    private fun notify(draft: Draft) {
        val granted =
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(
                ChannelId,
                context.getString(R.string.recorder_channel_clips),
                NotificationManager.IMPORTANCE_HIGH,
            )
        )
        val trim = openDraft(draft.id)
        val notification =
            Notification.Builder(context, ChannelId)
                .setSmallIcon(R.drawable.ic_stat_recording)
                .setColor(Coral)
                // Nothing private in it, and Android hides private text while a capture runs.
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setContentTitle(context.getString(R.string.recorder_clip_recorded))
                .setContentText(
                    context.getString(R.string.recorder_clip_captured, draft.duration.formatClock())
                )
                .setContentIntent(trim)
                .setAutoCancel(true)
                .addAction(action(R.string.recorder_action_trim, trim))
                .addAction(action(R.string.recorder_action_discard, discardDraft(draft.id)))
                .build()
        manager.notify(draft.id.notificationId(), notification)
    }

    private fun action(
        label: Int,
        intent: PendingIntent?,
    ): Notification.Action = Notification.Action.Builder(null, context.getString(label), intent).build()

    private fun openDraft(id: ClipId): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        launch.putExtra(ExtraDraftId, id.value)
        return PendingIntent.getActivity(
            context,
            id.notificationId(),
            launch,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }

    private fun discardDraft(id: ClipId): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id.notificationId(),
            Intent(context, DiscardDraftReceiver::class.java).putExtra(ExtraDraftId, id.value),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}

private fun ClipId.notificationId(): Int = value.hashCode()

/** The notification's "Discard" action. */
class DiscardDraftReceiver : BroadcastReceiver(), KoinComponent {
    private val drafts: DraftRepository by inject()
    private val scope: CoroutineScope by inject()

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val id = draftIdOf(intent) ?: return
        context.getSystemService(NotificationManager::class.java).cancel(id.notificationId())
        val pending = goAsync()
        scope.launch {
            drafts.discard(id)
            pending.finish()
        }
    }
}
