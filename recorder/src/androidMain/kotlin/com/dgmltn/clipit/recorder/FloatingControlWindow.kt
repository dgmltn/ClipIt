package com.dgmltn.clipit.recorder

import android.content.Context
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.dgmltn.clipit.design.ClipItTheme
import com.dgmltn.clipit.domain.OverlayPosition
import com.dgmltn.clipit.domain.Recorder
import com.dgmltn.clipit.domain.RecorderSettings
import com.dgmltn.clipit.domain.RecorderState
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Puts [FloatingControl] in a window over other apps. Its place is kept as the distance from the
 * screen's top right corner, so the pill grows away from the edge when a clip starts.
 */
internal class FloatingControlWindow(
    private val context: Context,
    private val recorder: Recorder,
    private val settings: RecorderSettings,
    private val scope: CoroutineScope,
) {
    private val windowManager = context.getSystemService(WindowManager::class.java)
    private val params =
        WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT,
            )
            .apply { gravity = Gravity.TOP or Gravity.END }
    private var shown: Shown? = null

    private class Shown(
        val view: ComposeView,
        val owner: OverlayOwner,
    )

    fun show() {
        if (shown != null) return
        val owner = OverlayOwner()
        val view =
            ComposeView(context).apply {
                setViewTreeLifecycleOwner(owner)
                setViewTreeViewModelStoreOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setContent {
                    val state by recorder.state.collectAsStateWithLifecycle()
                    ClipItTheme {
                        FloatingControl(
                            recording = (state as? RecorderState.Recording)?.elapsed,
                            onStart = recorder::startClip,
                            onStop = recorder::stopClip,
                            onDrag = { amount -> moveBy(amount.x, amount.y) },
                            onDragEnd = ::savePosition,
                        )
                    }
                }
            }
        shown = Shown(view, owner)
        scope.launch {
            val position = settings.floatingControlPosition.first() ?: defaultPosition()
            params.x = position.x
            params.y = position.y
            // Hidden again while the position was being read.
            if (shown?.view !== view) return@launch
            owner.start()
            windowManager.addView(view, params)
        }
    }

    fun hide() {
        val shown = shown ?: return
        this.shown = null
        if (shown.view.isAttachedToWindow) windowManager.removeView(shown.view)
        shown.owner.stop()
    }

    private fun defaultPosition(): OverlayPosition {
        val metrics = context.resources.displayMetrics
        return OverlayPosition(x = (4 * metrics.density).roundToInt(), y = metrics.heightPixels / 2)
    }

    private fun moveBy(
        dx: Float,
        dy: Float,
    ) {
        val view = shown?.view ?: return
        val metrics = context.resources.displayMetrics
        params.x = (params.x - dx.roundToInt()).coerceIn(0, metrics.widthPixels - view.width)
        params.y = (params.y + dy.roundToInt()).coerceIn(0, metrics.heightPixels - view.height)
        if (view.isAttachedToWindow) windowManager.updateViewLayout(view, params)
    }

    private fun savePosition() {
        val position = OverlayPosition(params.x, params.y)
        scope.launch { settings.setFloatingControlPosition(position) }
    }
}

/** What a [ComposeView] expects to find around it, for one that lives outside any activity. */
private class OverlayOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {
    private val registry = LifecycleRegistry(this)
    private val savedState = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = registry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedState.savedStateRegistry

    override val viewModelStore = ViewModelStore()

    fun start() {
        savedState.performRestore(null)
        registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    fun stop() {
        registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        viewModelStore.clear()
    }
}
