package com.example.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.data.AppPreferences
import com.example.util.ProtectedAppsHelper
import com.example.util.UsageTracker

/**
 * Resilient AccessibilityService that enforces daily app usage limits by returning immediately
 * to the Home Screen via [GLOBAL_ACTION_HOME] without showing any Time Over screen, popup, or overlay.
 *
 * Reliability features:
 * - Listens to both `TYPE_WINDOW_STATE_CHANGED` and `TYPE_WINDOWS_CHANGED` (50ms timeout).
 * - Logs foreground packages and explicitly verifies protected system/launcher filtering.
 * - Clears tracking & stops pending retries when the Default Home Launcher, Phone Settings,
 *   or this app enters the foreground.
 * - `forceGoHome()` uses a 250ms anti-flood guard plus a ~200ms follow-up retry if the blocked app
 *   remains in the foreground (e.g., during portrait-to-landscape game rotations or splash screens).
 * - Continuous 350ms `enforceRunnable` foreground loop prevents missed repeated open attempts.
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var currentForegroundPackage: String? = null

    @Volatile
    private var lastHomeActionElapsedMs: Long = 0L

    private var isEnforceLoopActive: Boolean = false
    private var pendingRetryRunnable: Runnable? = null

    private val enforceRunnable = object : Runnable {
        override fun run() {
            val activePkg = currentForegroundPackage
            if (activePkg == null || ProtectedAppsHelper.isProtectedPackage(this@AppBlockerAccessibilityService, activePkg)) {
                stopEnforcementLoop()
                return
            }

            val limitMinutes = AppPreferences.getAppLimitMinutes(this@AppBlockerAccessibilityService, activePkg)
            if (limitMinutes <= 0) {
                stopEnforcementLoop()
                return
            }

            val usedMinutesToday = UsageTracker.getTodayUsageMinutes(this@AppBlockerAccessibilityService, activePkg)
            if (usedMinutesToday >= limitMinutes) {
                Log.d(
                    TAG,
                    "Periodic loop enforcing limit for $activePkg ($usedMinutesToday/${limitMinutes}m)"
                )
                forceGoHome(activePkg)
            }

            mainHandler.postDelayed(this, ENFORCE_LOOP_INTERVAL_MS)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val eventType = event.eventType
        if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED
        ) {
            return
        }

        val packageName = event.packageName?.toString()?.takeIf { it.isNotBlank() }
            ?: run {
                // TYPE_WINDOWS_CHANGED may emit without a packageName; keep periodic check active if needed
                currentForegroundPackage?.let { evaluateForegroundPackage(it) }
                return
            }

        // Ignore transient OS chrome (e.g., SystemUI status/nav bar overlays during game fullscreen/rotation)
        if (ProtectedAppsHelper.isTransientSystemUiPackage(packageName)) {
            if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
                Log.d(TAG, "Foreground package: $packageName | status=FILTERED (transient SystemUI)")
            }
            return
        }

        val isHomeLauncher = ProtectedAppsHelper.isHomeLauncherPackage(this, packageName)
        val isProtected = isHomeLauncher || ProtectedAppsHelper.isProtectedPackage(this, packageName)

        if (eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            if (isProtected) {
                Log.d(
                    TAG,
                    "Foreground package: $packageName | status=FILTERED (protected system/launcher/self)"
                )
            } else {
                Log.d(
                    TAG,
                    "Foreground package: $packageName | status=ACTIVE_MONITORED"
                )
            }
        }

        if (isProtected) {
            // User safely reached Home Launcher, Phone Settings, or our own app:
            // clear active tracking and cancel any pending Home retries/loops.
            clearEnforcementState()
            return
        }

        currentForegroundPackage = packageName
        evaluateForegroundPackage(packageName)
    }

    private fun evaluateForegroundPackage(packageName: String) {
        if (ProtectedAppsHelper.isProtectedPackage(this, packageName)) {
            clearEnforcementState()
            return
        }

        val limitMinutes = AppPreferences.getAppLimitMinutes(this, packageName)
        if (limitMinutes <= 0) {
            stopEnforcementLoop()
            cancelFollowUpRetry()
            return
        }

        startEnforcementLoop()

        val usedMinutesToday = UsageTracker.getTodayUsageMinutes(this, packageName)
        if (usedMinutesToday >= limitMinutes) {
            Log.d(
                TAG,
                "Limit reached for $packageName ($usedMinutesToday/${limitMinutes}m) -> forceGoHome()"
            )
            forceGoHome(packageName)
        }
    }

    /**
     * Immediately sends the user back to the Home Screen via [GLOBAL_ACTION_HOME] with a short
     * 250ms anti-flood guard, and schedules a 200ms follow-up retry in case heavy games or
     * portrait-to-landscape transitions swallow the first Home action.
     */
    private fun forceGoHome(targetPackage: String) {
        val nowElapsed = SystemClock.elapsedRealtime()
        if (nowElapsed - lastHomeActionElapsedMs < ANTI_FLOOD_MS) {
            return
        }

        lastHomeActionElapsedMs = nowElapsed
        performGlobalAction(GLOBAL_ACTION_HOME)

        cancelFollowUpRetry()
        val retryRunnable = Runnable {
            val stillForegroundPkg = currentForegroundPackage
            if (stillForegroundPkg == targetPackage &&
                !ProtectedAppsHelper.isProtectedPackage(this, stillForegroundPkg)
            ) {
                val limitMinutes = AppPreferences.getAppLimitMinutes(this, stillForegroundPkg)
                val usedMinutes = UsageTracker.getTodayUsageMinutes(this, stillForegroundPkg)
                if (limitMinutes > 0 && usedMinutes >= limitMinutes) {
                    Log.d(TAG, "Follow-up retry GLOBAL_ACTION_HOME for $stillForegroundPkg")
                    lastHomeActionElapsedMs = SystemClock.elapsedRealtime()
                    performGlobalAction(GLOBAL_ACTION_HOME)
                }
            }
        }
        pendingRetryRunnable = retryRunnable
        mainHandler.postDelayed(retryRunnable, FOLLOW_UP_RETRY_DELAY_MS)
    }

    private fun startEnforcementLoop() {
        if (isEnforceLoopActive) return
        isEnforceLoopActive = true
        mainHandler.postDelayed(enforceRunnable, ENFORCE_LOOP_INTERVAL_MS)
    }

    private fun stopEnforcementLoop() {
        isEnforceLoopActive = false
        mainHandler.removeCallbacks(enforceRunnable)
    }

    private fun cancelFollowUpRetry() {
        pendingRetryRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingRetryRunnable = null
    }

    private fun clearEnforcementState() {
        currentForegroundPackage = null
        stopEnforcementLoop()
        cancelFollowUpRetry()
    }

    override fun onInterrupt() {
        clearEnforcementState()
        mainHandler.removeCallbacksAndMessages(null)
    }

    override fun onDestroy() {
        clearEnforcementState()
        mainHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    companion object {
        private const val TAG = "DriveGameGuard"
        private const val ANTI_FLOOD_MS = 250L
        private const val FOLLOW_UP_RETRY_DELAY_MS = 200L
        private const val ENFORCE_LOOP_INTERVAL_MS = 350L
    }
}
