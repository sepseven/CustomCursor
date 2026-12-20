package com.customcursor.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.input.InputManager
import android.os.Build
import android.util.Log
import android.view.*
import android.view.accessibility.AccessibilityEvent
import android.widget.ImageView
import com.customcursor.app.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlin.math.roundToInt

enum class OverlayState { DISCONNECTED, READY, WAITING, TRACKING, ERROR }

class CursorAccessibilityService : AccessibilityService(), InputManager.InputDeviceListener {
    companion object {
        private val state = MutableStateFlow(OverlayState.DISCONNECTED)
        val status = state.asStateFlow()
        private val requested = MutableStateFlow(false)
        fun requestTracking(enable: Boolean) {
            if (state.value != OverlayState.DISCONNECTED) requested.value = enable
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var session: Job? = null
    private val windows by lazy { getSystemService(WindowManager::class.java) }
    private val inputs by lazy { getSystemService(InputManager::class.java) }
    private var overlay: ImageView? = null
    private var art: CursorArt? = null
    private var device = -1
    private var x = 0f
    private var y = 0f
    private var pending = false
    private val params = WindowManager.LayoutParams(
        1, 1, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.LEFT
        if (Build.VERSION.SDK_INT >= 30) {
            setFitInsetsTypes(0)
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        session?.cancel()
        stopTracking()
        requested.value = false
        state.value = OverlayState.READY
        session = scope.launch {
            requested.collectLatest { enable ->
                if (!enable) {
                    stopTracking()
                    state.value = OverlayState.READY
                    return@collectLatest
                }
                try {
                    savedCursor.collect { config ->
                        val icon = CursorArt(config, resources.displayMetrics.density)
                        art = icon
                        params.width = icon.bitmap.width
                        params.height = icon.bitmap.height
                        val current = overlay
                        if (current == null) {
                            val view = ImageView(this@CursorAccessibilityService)
                            view.alpha = 0f
                            view.setImageBitmap(icon.bitmap)
                            windows.addView(view, params)
                            overlay = view
                            inputs.registerInputDeviceListener(this@CursorAccessibilityService, null)
                            // Public onMotionEvent intercepts the whole source. Never subscribe
                            // at boot or merely because the service has been enabled.
                            check(Build.VERSION.SDK_INT >= 34)
                            serviceInfo = serviceInfo.apply { motionEventSources = InputDevice.SOURCE_MOUSE }
                            state.value = OverlayState.WAITING
                        } else {
                            current.setImageBitmap(icon.bitmap)
                            scheduleMove(current)
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (failure: Exception) {
                    fail(failure)
                }
            }
        }
    }

    override fun onMotionEvent(event: MotionEvent) {
        val view = overlay ?: return
        if (!event.isFromSource(InputDevice.SOURCE_MOUSE)) return
        when (event.actionMasked) {
            MotionEvent.ACTION_CANCEL -> hide()
            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE,
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP, MotionEvent.ACTION_MOVE,
            MotionEvent.ACTION_SCROLL -> {
                device = event.deviceId
                x = event.rawX
                y = event.rawY
                scheduleMove(view)
            }
        }
    }

    private fun scheduleMove(view: View) {
        if (!pending && device != -1) {
            pending = true
            view.postOnAnimation(move)
        }
    }

    private val move = Runnable {
        pending = false
        val view = overlay ?: return@Runnable
        val icon = art ?: return@Runnable
        if (device == -1) return@Runnable
        params.x = (x - icon.hotX).roundToInt()
        params.y = (y - icon.hotY).roundToInt()
        try {
            windows.updateViewLayout(view, params)
            view.alpha = 1f
            if (state.value != OverlayState.TRACKING) state.value = OverlayState.TRACKING
        } catch (failure: RuntimeException) {
            fail(failure)
        }
    }

    private fun hide() {
        device = -1
        overlay?.alpha = 0f
        if (overlay != null) state.value = OverlayState.WAITING
    }

    override fun onInputDeviceRemoved(deviceId: Int) {
        if (device == deviceId) hide()
    }
    override fun onInputDeviceAdded(deviceId: Int) = Unit
    override fun onInputDeviceChanged(deviceId: Int) = Unit

    private fun fail(failure: Exception) {
        Log.e("CursorOverlay", "Could not run mouse overlay", failure)
        stopTracking()
        state.value = OverlayState.ERROR
    }

    private fun stopTracking() {
        art = null
        val view = overlay ?: return
        overlay = null
        if (Build.VERSION.SDK_INT >= 34) {
            runCatching { serviceInfo?.let { info -> serviceInfo = info.apply { motionEventSources = 0 } } }
                .onFailure { disableSelf() }
        }
        inputs.unregisterInputDeviceListener(this)
        view.removeCallbacks(move)
        pending = false
        runCatching { windows.removeViewImmediate(view) }
        device = -1
    }

    private fun disconnect() {
        session?.cancel()
        requested.value = false
        stopTracking()
        state.value = OverlayState.DISCONNECTED
    }

    override fun onUnbind(intent: Intent): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnect()
        scope.cancel()
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}
