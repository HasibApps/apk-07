package com.example.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.data.AppPreferences
import com.example.util.ProtectedAppsHelper
import com.example.util.ShizukuHelper
import com.example.util.UsageTracker

/**
 * Enforces daily limits. A loop runs for as long as the service is connected and reads the
 * foreground app from the usage event log, so keyboards, pop-ups and toasts cannot stop it.
 * Accessibility window events only trigger an earlier check.
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    private var thread: HandlerThread? = null
    private var handler: Handler? = null
    private var lastActionMs = 0L

    private val tick = object : Runnable {
        override fun run() {
            var delay = IDLE_INTERVAL_MS
            try {
                val power = getSystemService(POWER_SERVICE) as PowerManager
                if (power.isInteractive && AppPreferences.getAllAppLimits(this@AppBlockerAccessibilityService).isNotEmpty()) {
                    delay = CHECK_INTERVAL_MS
                    enforce()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Check failed", e)
            }
            handler?.postDelayed(this, delay)
        }
    }

    private fun enforce() {
        val snapshot = UsageTracker.takeSnapshot(this)
        val pkg = snapshot.foregroundPackage ?: return
        val limit = AppPreferences.getAppLimitMinutes(this, pkg)
        if (limit <= 0 || ProtectedAppsHelper.isProtectedPackage(this, pkg)) return
        if ((snapshot.usageMillis[pkg] ?: 0L) < limit * 60_000L) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastActionMs < ACTION_GAP_MS) return
        lastActionMs = now

        Log.d(TAG, "Limit reached for $pkg (${limit}m)")
        performGlobalAction(GLOBAL_ACTION_HOME)

        if (AppPreferences.isShizukuModeEnabled(this) && ShizukuHelper.isReady()) {
            ShizukuHelper.forceStop(pkg)
            if (AppPreferences.isWifiAutoOffEnabled(this)) ShizukuHelper.disableWifi()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        stopLoop()
        val worker = HandlerThread("limit-guard").apply { start() }
        thread = worker
        handler = Handler(worker.looper).also { it.post(tick) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val h = handler ?: return
        h.removeCallbacks(tick)
        h.postDelayed(tick, EVENT_DEBOUNCE_MS)
    }

    private fun stopLoop() {
        handler?.removeCallbacksAndMessages(null)
        handler = null
        thread?.quitSafely()
        thread = null
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        stopLoop()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "DriveGameGuard"
        private const val CHECK_INTERVAL_MS = 1000L
        private const val IDLE_INTERVAL_MS = 3000L
        private const val EVENT_DEBOUNCE_MS = 150L
        private const val ACTION_GAP_MS = 800L
    }
}
