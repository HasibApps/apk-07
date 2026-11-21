package com.example.util

import android.app.usage.UsageEvents
import android.app.usage.UsageStats
import android.app.usage.UsageStatsManager
import android.content.Context
import com.example.R
import java.util.Calendar

/**
 * Queries today's foreground app usage from [UsageStatsManager] starting at 00:00:00 local time.
 *
 * Combines `queryUsageStats(INTERVAL_DAILY, startOfDay, now)` with real-time `queryEvents(startOfDay, now)`
 * (`ACTIVITY_RESUMED`/`MOVE_TO_FOREGROUND` and `ACTIVITY_PAUSED`/`MOVE_TO_BACKGROUND`) so active
 * foreground seconds/minutes are never stale when a user is right at their daily limit.
 */
object UsageTracker {

    data class ForegroundEventRecord(
        val packageName: String,
        val timestampMillis: Long,
        val isForegroundEnter: Boolean,
        val isForegroundExit: Boolean
    )

    /**
     * Returns epoch milliseconds for 00:00:00.000 of the current local day.
     */
    fun getStartOfDayMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calendar.timeInMillis
    }

    /**
     * Returns a map of packageName -> foreground usage duration in milliseconds for today,
     * taking the maximum of daily stats buckets and real-time event session totals.
     */
    fun getTodayUsageMapMillis(context: Context): Map<String, Long> {
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return emptyMap()

        val now = System.currentTimeMillis()
        val startOfDay = getStartOfDayMillis(now)

        val bucketMap = queryDailyBucketsMillis(usageStatsManager, startOfDay, now)
        val eventMap = queryEventDurationsMillis(usageStatsManager, startOfDay, now)

        val combined = HashMap<String, Long>(bucketMap.size + eventMap.size)
        val allPackages = HashSet<String>(bucketMap.keys).apply { addAll(eventMap.keys) }
        for (pkg in allPackages) {
            val bestMillis = maxOf(bucketMap[pkg] ?: 0L, eventMap[pkg] ?: 0L)
            if (bestMillis > 0L) {
                combined[pkg] = bestMillis
            }
        }
        return combined
    }

    /**
     * Returns today's foreground usage in whole minutes for a single [packageName],
     * merging daily bucket stats and live `queryEvents` foreground sessions up to `now`.
     */
    fun getTodayUsageMinutes(context: Context, packageName: String): Int {
        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return 0

        val now = System.currentTimeMillis()
        val startOfDay = getStartOfDayMillis(now)

        val bucketMillis = queryDailyBucketsMillis(usageStatsManager, startOfDay, now, targetPackage = packageName)[packageName] ?: 0L
        val eventMillis = queryEventDurationsMillis(usageStatsManager, startOfDay, now, targetPackage = packageName)[packageName] ?: 0L

        return millisToWholeMinutes(maxOf(bucketMillis, eventMillis))
    }

    private fun queryDailyBucketsMillis(
        usageStatsManager: UsageStatsManager,
        startOfDay: Long,
        now: Long,
        targetPackage: String? = null
    ): Map<String, Long> {
        val stats: List<UsageStats> = try {
            usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startOfDay,
                now
            ) ?: emptyList()
        } catch (_: SecurityException) {
            emptyList()
        }

        val grouped = stats
            .filter {
                it.packageName != null &&
                    (targetPackage == null || it.packageName == targetPackage) &&
                    it.totalTimeInForeground > 0L &&
                    it.lastTimeStamp >= startOfDay
            }
            .groupBy { it.packageName }

        val result = HashMap<String, Long>(grouped.size)
        grouped.forEach { (packageName, buckets) ->
            val todayBuckets = buckets.filter { it.firstTimeStamp >= startOfDay - 60_000L }
            val totalMillis = if (todayBuckets.isNotEmpty()) {
                todayBuckets.sumOf { it.totalTimeInForeground }
            } else {
                buckets.maxByOrNull { it.lastTimeStamp }?.totalTimeInForeground ?: 0L
            }
            if (totalMillis > 0L) {
                result[packageName] = totalMillis
            }
        }
        return result
    }

    private fun queryEventDurationsMillis(
        usageStatsManager: UsageStatsManager,
        startOfDay: Long,
        now: Long,
        targetPackage: String? = null
    ): Map<String, Long> {
        val records = ArrayList<ForegroundEventRecord>()
        try {
            val events = usageStatsManager.queryEvents(startOfDay, now)
            val event = UsageEvents.Event()
            while (events != null && events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                if (targetPackage != null && pkg != targetPackage) continue

                @Suppress("DEPRECATION")
                val isEnter = event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                    event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND
                @Suppress("DEPRECATION")
                val isExit = event.eventType == UsageEvents.Event.ACTIVITY_PAUSED ||
                    event.eventType == UsageEvents.Event.MOVE_TO_BACKGROUND ||
                    event.eventType == UsageEvents.Event.ACTIVITY_STOPPED

                if (isEnter || isExit) {
                    records.add(
                        ForegroundEventRecord(
                            packageName = pkg,
                            timestampMillis = event.timeStamp,
                            isForegroundEnter = isEnter,
                            isForegroundExit = isExit
                        )
                    )
                }
            }
        } catch (_: SecurityException) {
            return emptyMap()
        }

        return computeEventDurationsMillis(records, startOfDay, now)
    }

    /**
     * Pure calculation of foreground session durations per package from ordered [records]
     * inside `[startOfDay, now]`, including currently active (unpaused) sessions up to [now].
     */
    fun computeEventDurationsMillis(
        records: List<ForegroundEventRecord>,
        startOfDay: Long,
        now: Long
    ): Map<String, Long> {
        if (records.isEmpty()) return emptyMap()

        val totals = HashMap<String, Long>()
        val openSessionStart = HashMap<String, Long>()

        for (record in records.sortedBy { it.timestampMillis }) {
            val pkg = record.packageName
            val ts = record.timestampMillis.coerceIn(startOfDay, now)

            if (record.isForegroundEnter) {
                if (!openSessionStart.containsKey(pkg)) {
                    openSessionStart[pkg] = ts
                }
            } else if (record.isForegroundExit) {
                val startedAt = openSessionStart.remove(pkg)
                if (startedAt != null) {
                    totals[pkg] = (totals[pkg] ?: 0L) + (ts - startedAt).coerceAtLeast(0L)
                } else if (!totals.containsKey(pkg)) {
                    // App was already in foreground across midnight (before startOfDay)
                    totals[pkg] = (ts - startOfDay).coerceAtLeast(0L)
                }
            }
        }

        // Add ongoing active foreground sessions up to 'now' so real-time usage is never stale
        for ((pkg, startedAt) in openSessionStart) {
            totals[pkg] = (totals[pkg] ?: 0L) + (now - startedAt).coerceAtLeast(0L)
        }

        return totals
    }

    fun millisToWholeMinutes(millis: Long): Int {
        if (millis <= 0L) return 0
        return (millis / 60_000L).toInt()
    }

    /**
     * Formats [totalMinutes] into a concise readable string such as "1h 25m", "15m", or "2h".
     */
    fun formatMinutes(context: Context, totalMinutes: Int): String {
        val safeMinutes = totalMinutes.coerceAtLeast(0)
        val hours = safeMinutes / 60
        val minutes = safeMinutes % 60
        return when {
            hours > 0 && minutes > 0 -> context.getString(R.string.time_hours_minutes, hours, minutes)
            hours > 0 -> context.getString(R.string.time_hours_only, hours)
            else -> context.getString(R.string.time_minutes_only, minutes)
        }
    }
}
