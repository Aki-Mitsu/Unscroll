package app.unscroll.data.network

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build

internal data class ForegroundAppSample(
    val packageName: String?,
    val foregroundSinceMillis: Long,
    val trackedAppInForeground: Boolean
) {
    val available: Boolean get() = true
}

/**
 * Reads foreground app transitions from Usage Access. NetworkStats history uses
 * coarse buckets and is not suitable for short session timing.
 */
internal object ForegroundAppRepository {
    private const val FILE = "foreground_app_state"
    private const val LAST_QUERY = "last_query"
    private const val FOREGROUND_PACKAGE = "foreground_package"
    private const val FOREGROUND_SINCE = "foreground_since"
    private const val MAX_STATE_AGE_MILLIS = 24 * 60 * 60 * 1_000L

    fun sample(context: Context, now: Long = System.currentTimeMillis()): ForegroundAppSample? {
        if (!NetworkUsageRepository.hasUsageAccess(context)) return null

        return runCatching {
            val preferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            val previousQuery = preferences.getLong(LAST_QUERY, 0L)
            val canResumeState = previousQuery in (now - MAX_STATE_AGE_MILLIS)..now
            val begin = if (canResumeState) {
                maxOf(now - MAX_STATE_AGE_MILLIS, previousQuery - 1_000L)
            } else {
                now - MAX_STATE_AGE_MILLIS
            }
            var foregroundPackage = if (canResumeState) preferences.getString(FOREGROUND_PACKAGE, null) else null
            var foregroundSince = if (canResumeState) preferences.getLong(FOREGROUND_SINCE, 0L) else 0L
            val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return null
            val events = manager.queryEvents(begin, now) ?: return null
            val event = UsageEvents.Event()

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                when {
                    isResumed(event.eventType) -> {
                        foregroundPackage = event.packageName
                        foregroundSince = event.timeStamp
                    }
                    isPaused(event.eventType) && foregroundPackage == event.packageName -> {
                        foregroundPackage = null
                        foregroundSince = 0L
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                        event.eventType == UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                        foregroundPackage = null
                        foregroundSince = 0L
                    }
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        event.eventType == UsageEvents.Event.DEVICE_SHUTDOWN -> {
                        foregroundPackage = null
                        foregroundSince = 0L
                    }
                }
            }

            preferences.edit()
                .putLong(LAST_QUERY, now)
                .putString(FOREGROUND_PACKAGE, foregroundPackage)
                .putLong(FOREGROUND_SINCE, foregroundSince)
                .apply()
            ForegroundAppSample(
                foregroundPackage,
                foregroundSince,
                foregroundPackage?.let { NetworkUsageRepository.isMonitoredPackage(context, it) } == true
            )
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun isResumed(type: Int): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            type == UsageEvents.Event.ACTIVITY_RESUMED
        } else {
            type == UsageEvents.Event.MOVE_TO_FOREGROUND
        }

    @Suppress("DEPRECATION")
    private fun isPaused(type: Int): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            type == UsageEvents.Event.ACTIVITY_PAUSED
        } else {
            type == UsageEvents.Event.MOVE_TO_BACKGROUND
        }
}
