package app.unscroll.data.network

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import app.unscroll.data.local.preferences.MonitoredPackageClassification
import app.unscroll.data.local.preferences.MonitoredAppsPreferences

internal data class ForegroundAppSample(
    val packageName: String?,
    val foregroundSinceMillis: Long,
    val classification: MonitoredPackageClassification,
    val stateSource: String,
    val queriedEventCount: Int = 0,
    val resumedEventCount: Int = 0,
    val pausedEventCount: Int = 0,
    val transitionTrace: List<String> = emptyList(),
    val queryWindowStartMillis: Long = 0L,
    val priorQueryAgeMillis: Long? = null,
    val unavailableReason: String? = null
) {
    val available: Boolean
        get() = classification != MonitoredPackageClassification.UNAVAILABLE

    val trackedAppInForeground: Boolean
        get() = classification == MonitoredPackageClassification.SUPPORTED_AND_ENABLED

    val appKey: String?
        get() = packageName?.let(MonitoredAppsPreferences::appKeyForPackage)
}

/**
 * Reads Usage Access transitions and reports only safe app classifications in diagnostics.
 * The raw package name is retained for matching, but must not be written to Logcat.
 */
internal object ForegroundAppRepository {
    private const val FILE = "foreground_app_state"
    private const val LAST_QUERY = "last_query"
    private const val FOREGROUND_PACKAGE = "foreground_package"
    private const val FOREGROUND_ACTIVITY = "foreground_activity"
    private const val FOREGROUND_SINCE = "foreground_since"
    private const val MAX_STATE_AGE_MILLIS = 24 * 60 * 60 * 1_000L
    private const val MAX_DIAGNOSTIC_TRANSITIONS = 8

    fun sample(context: Context, now: Long = System.currentTimeMillis()): ForegroundAppSample {
        if (!NetworkUsageRepository.hasUsageAccess(context)) {
            return unavailable("usage_access_unavailable")
        }

        return try {
            sampleWithAccess(context, now)
        } catch (error: Exception) {
            unavailable("foreground_query_error_${error.javaClass.simpleName}")
        }
    }

    private fun sampleWithAccess(context: Context, now: Long): ForegroundAppSample {
        val preferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val previousQuery = preferences.getLong(LAST_QUERY, 0L)
        val canResumeState = previousQuery in (now - MAX_STATE_AGE_MILLIS)..now
        val begin = if (canResumeState) {
            // Re-read a short overlap so delayed UsageEvents from OEM builds are not missed.
            maxOf(now - MAX_STATE_AGE_MILLIS, previousQuery - 15_000L)
        } else {
            now - MAX_STATE_AGE_MILLIS
        }
        var foregroundPackage =
            if (canResumeState) preferences.getString(FOREGROUND_PACKAGE, null) else null
        var foregroundActivity =
            if (canResumeState) preferences.getString(FOREGROUND_ACTIVITY, null) else null
        var foregroundSince =
            if (canResumeState) preferences.getLong(FOREGROUND_SINCE, 0L) else 0L
        var stateSource = if (foregroundPackage != null) "persisted_state" else "no_prior_state"

        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return unavailable("usage_stats_manager_unavailable")
        val events = try {
            manager.queryEvents(begin, now)
        } catch (error: Exception) {
            return unavailable("usage_events_query_error_${error.javaClass.simpleName}")
        } ?: return unavailable("usage_events_query_returned_null")

        val event = UsageEvents.Event()
        var eventCount = 0
        var resumedCount = 0
        var pausedCount = 0
        val transitions = mutableListOf<String>()

        fun recordTransition(kind: String, packageName: String?) {
            val classification =
                MonitoredAppsPreferences.classifyPackage(context, packageName)
            val safeAppLabel = when (classification) {
                MonitoredPackageClassification.SUPPORTED_AND_ENABLED ->
                    MonitoredAppsPreferences.appKeyForPackage(packageName.orEmpty()) ?: "supported"
                MonitoredPackageClassification.SUPPORTED_BUT_DISABLED ->
                    "${MonitoredAppsPreferences.appKeyForPackage(packageName.orEmpty()) ?: "supported"}_disabled"
                MonitoredPackageClassification.UNLISTED -> "unlisted"
                MonitoredPackageClassification.NO_FOREGROUND -> "none"
                MonitoredPackageClassification.UNAVAILABLE -> "unavailable"
            }
            transitions += "${kind}_$safeAppLabel"
            if (transitions.size > MAX_DIAGNOSTIC_TRANSITIONS) transitions.removeAt(0)
        }

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            eventCount += 1
            when {
                isResumed(event.eventType) -> {
                    resumedCount += 1
                    foregroundPackage = event.packageName
                    foregroundActivity = event.className
                    foregroundSince = event.timeStamp
                    stateSource = "resume_event"
                    recordTransition("resumed", foregroundPackage)
                }
                isPaused(event.eventType) -> {
                    pausedCount += 1
                    recordTransition("paused", event.packageName)
                    val sameForegroundActivity = foregroundPackage == event.packageName &&
                        (foregroundActivity == null || foregroundActivity == event.className)
                    if (sameForegroundActivity) {
                        foregroundPackage = null
                        foregroundActivity = null
                        foregroundSince = 0L
                        stateSource = "pause_event"
                    }
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                    event.eventType == UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                    foregroundPackage = null
                    foregroundActivity = null
                    foregroundSince = 0L
                    stateSource = "screen_non_interactive"
                    transitions += "screen_non_interactive"
                    if (transitions.size > MAX_DIAGNOSTIC_TRANSITIONS) transitions.removeAt(0)
                }
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    event.eventType == UsageEvents.Event.DEVICE_SHUTDOWN -> {
                    foregroundPackage = null
                    foregroundActivity = null
                    foregroundSince = 0L
                    stateSource = "device_shutdown"
                    transitions += "device_shutdown"
                    if (transitions.size > MAX_DIAGNOSTIC_TRANSITIONS) transitions.removeAt(0)
                }
            }
        }

        val editor = preferences.edit()
            .putLong(LAST_QUERY, now)
            .putString(FOREGROUND_PACKAGE, foregroundPackage)
            .putLong(FOREGROUND_SINCE, foregroundSince)
        if (foregroundActivity == null) editor.remove(FOREGROUND_ACTIVITY)
        else editor.putString(FOREGROUND_ACTIVITY, foregroundActivity)
        editor.apply()

        return ForegroundAppSample(
            packageName = foregroundPackage,
            foregroundSinceMillis = foregroundSince,
            classification = MonitoredAppsPreferences.classifyPackage(context, foregroundPackage),
            stateSource = stateSource,
            queriedEventCount = eventCount,
            resumedEventCount = resumedCount,
            pausedEventCount = pausedCount,
            transitionTrace = transitions.toList(),
            queryWindowStartMillis = begin,
            priorQueryAgeMillis = previousQuery.takeIf { it > 0L }?.let { now - it }
        )
    }

    private fun unavailable(reason: String) = ForegroundAppSample(
        packageName = null,
        foregroundSinceMillis = 0L,
        classification = MonitoredPackageClassification.UNAVAILABLE,
        stateSource = "unavailable",
        unavailableReason = reason
    )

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
