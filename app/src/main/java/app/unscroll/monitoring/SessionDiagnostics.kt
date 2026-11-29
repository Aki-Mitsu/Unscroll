package app.unscroll.monitoring

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import app.unscroll.data.network.ForegroundAppSample
import app.unscroll.data.network.UsageSnapshot

/** Temporary, debug-build-only diagnostics for network session testing. */
internal object SessionDiagnostics {
    const val TAG = "UnscrollSessionDiag"

    fun log(context: Context, message: String) {
        val isDebuggable = context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (isDebuggable) Log.d(TAG, message)
    }

    fun logNetworkSnapshot(context: Context, snapshot: UsageSnapshot?, failure: Throwable?) {
        if (snapshot == null) {
            val error = failure?.javaClass?.simpleName ?: "unknown"
            log(context, "network snapshot unavailable error=$error")
            return
        }

        log(
            context,
            "network snapshot elapsedRealtimeMs=${snapshot.sampledAtElapsedRealtimeMillis} " +
                "apps=${snapshot.apps.size}"
        )
        snapshot.apps.filter { it.key.isNotBlank() }.forEach { app ->
            log(
                context,
                "counters app=${app.key} installed=${app.installed} " +
                    "mobileBytes=${app.mobileBytes ?: "unavailable"} " +
                    "wifiBytes=${app.wifiBytes ?: "unavailable"}"
            )
        }
    }

    fun logForeground(context: Context, sample: ForegroundAppSample, now: Long) {
        val transitions = sample.transitionTrace
            .takeLast(8)
            .joinToString(separator = ",")
            .ifBlank { "none" }
        log(
            context,
            "foreground classification=${sample.classification} app=${sample.appKey ?: "none"} " +
                "monitoredMatch=${sample.trackedAppInForeground} stateSource=${sample.stateSource} " +
                "eventCount=${sample.queriedEventCount} resumedCount=${sample.resumedEventCount} " +
                "pausedCount=${sample.pausedEventCount} queryStartWallMs=${sample.queryWindowStartMillis} " +
                "priorQueryAgeMs=${sample.priorQueryAgeMillis ?: "unknown"} " +
                "foregroundSinceWallMs=${sample.foregroundSinceMillis} sampleWallMs=$now " +
                "transitions=$transitions unavailableReason=${sample.unavailableReason ?: "none"}"
        )
    }
}
