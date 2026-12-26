package app.privacyguard

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.sqrt

class ChatCurtainService : AccessibilityService(), SensorEventListener {
    companion object {
        const val PREFS = "privacy_guard_local_settings"
        const val WHATSAPP_ENABLED = "whatsapp_enabled"
        const val INSTAGRAM_ENABLED = "instagram_enabled"
        const val DISCLOSURE_ACCEPTED = "accessibility_disclosure_accepted"
        private const val SHAKE_THRESHOLD = 25.0f
        private const val SHAKE_RELEASE_THRESHOLD = 17.0f
        private const val SHAKE_COOLDOWN_MS = 900L
        private const val CHAT_RECHECK_MS = 350L
    }

    private lateinit var sensors: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeAt = 0L
    private var lastEventAt = 0L
    private var activePackage: String? = null
    private var likelyChat = false
    private var sensorRegistered = false
    private var shakeArmed = true
    private val mainHandler = Handler(Looper.getMainLooper())
    private val delayedWindowCheck = Runnable {
        val root = rootInActiveWindow
        val foregroundPackage = root?.packageName?.toString()
        if (root != null && foregroundPackage != null && isSelected(foregroundPackage)) {
            activePackage = foregroundPackage
            setChatActive(looksLikeChat(root))
        } else {
            activePackage = null
            setChatActive(false)
        }
    }
    private val overlayWindowManager: WindowManager
        get() = getSystemService(WINDOW_SERVICE) as WindowManager
    private var curtain: FrameLayout? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val now = System.currentTimeMillis()
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && now - lastEventAt < CHAT_RECHECK_MS) return
        lastEventAt = now
        mainHandler.removeCallbacks(delayedWindowCheck)
        mainHandler.postDelayed(delayedWindowCheck, 150)
    }

    private fun isSelected(packageName: String): Boolean {
        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        if (!prefs.getBoolean(DISCLOSURE_ACCEPTED, false)) return false
        return when (packageName) {
            "com.whatsapp" -> prefs.getBoolean(WHATSAPP_ENABLED, false)
            "com.instagram.android" -> prefs.getBoolean(INSTAGRAM_ENABLED, false)
            else -> false
        }
    }

    private fun setChatActive(active: Boolean) {
        likelyChat = active
        if (active && !sensorRegistered) {
            accelerometer?.let { sensorRegistered = sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        } else if (!active) {
            if (sensorRegistered) sensors.unregisterListener(this)
            sensorRegistered = false
            hideCurtain()
        }
    }

    // Structural-only heuristic: never inspect node.text, contentDescription, or screenshots.
    private fun looksLikeChat(root: AccessibilityNodeInfo): Boolean {
        var editableCount = 0
        var textViewCount = 0
        val pending = ArrayDeque<AccessibilityNodeInfo>()
        pending.add(root)
        var visited = 0
        while (pending.isNotEmpty() && visited < 500) {
            val node = pending.removeFirst()
            visited++
            if (node.isEditable) editableCount++
            if (node.className?.toString()?.endsWith("TextView") == true && node.isVisibleToUser) textViewCount++
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(pending::add)
            }
        }
        return editableCount >= 1 && textViewCount >= 3
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER || !likelyChat || activePackage == null) return
        val magnitude = sqrt(event.values[0] * event.values[0] + event.values[1] * event.values[1] + event.values[2] * event.values[2])
        if (magnitude <= SHAKE_RELEASE_THRESHOLD) shakeArmed = true
        val now = System.currentTimeMillis()
        if (magnitude >= SHAKE_THRESHOLD && shakeArmed && now - lastShakeAt >= SHAKE_COOLDOWN_MS) {
            lastShakeAt = now
            shakeArmed = false
            if (curtain == null) showCurtain() else hideCurtain()
        }
    }

    private fun showCurtain() {
        if (curtain != null) return
        val panel = FrameLayout(this).apply {
            setBackgroundColor(Color.rgb(18, 20, 26))
            isClickable = true
            setOnClickListener { hideCurtain() }
        }
        val label = TextView(this).apply {
            text = "Privacy curtain active\n\nTap or shake again to reveal"
            setTextColor(Color.WHITE)
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        panel.addView(label, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            android.graphics.PixelFormat.OPAQUE
        )
        params.gravity = Gravity.TOP or Gravity.START
        overlayWindowManager.addView(panel, params)
        curtain = panel
    }

    private fun hideCurtain() {
        curtain?.let { panel ->
            runCatching { overlayWindowManager.removeView(panel) }
        }
        curtain = null
    }

    override fun onInterrupt() {
        likelyChat = false
        hideCurtain()
    }

    override fun onDestroy() {
        hideCurtain()
        if (::sensors.isInitialized && sensorRegistered) sensors.unregisterListener(this)
        super.onDestroy()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onServiceConnected() {
        super.onServiceConnected()
        sensors = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
}
