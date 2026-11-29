package app.unscroll.domain.detection

internal enum class NetworkActivityClassification { ACTIVE, INACTIVE, UNKNOWN }

internal data class NetworkActivityCounters(
    val key: String,
    val identity: String,
    val packageNames: Set<String>,
    val mobileBytes: Long?,
    val wifiBytes: Long?
)

internal data class NetworkActivitySnapshot(
    val wallTimeMillis: Long,
    val elapsedRealtimeMillis: Long,
    val localDayStartMillis: Long,
    val apps: List<NetworkActivityCounters>
)

internal data class NetworkCounterPoint(val bytes: Long, val elapsedRealtimeMillis: Long)

internal data class NetworkAppBaseline(
    val identity: String,
    val localDayStartMillis: Long,
    val mobile: NetworkCounterPoint?,
    val wifi: NetworkCounterPoint?
)

internal data class NetworkActiveWindow(
    val appKey: String,
    val startElapsedMillis: Long,
    val endElapsedMillis: Long,
    val startWallMillis: Long,
    val durationMillis: Long
)

internal data class NetworkSessionState(
    val baselines: Map<String, NetworkAppBaseline> = emptyMap(),
    val lastSnapshotWallMillis: Long = 0L,
    val lastSnapshotElapsedMillis: Long = 0L,
    val lastDayStartMillis: Long = 0L,
    val lastForegroundPackage: String? = null,
    val confirmedActiveMillis: Long = 0L,
    val sessionStartedElapsedMillis: Long = 0L,
    val lastConfirmedElapsedMillis: Long = 0L,
    val lastConfirmedWallMillis: Long = 0L,
    val firedStagesMask: Int = 0,
    val pendingWindow: NetworkActiveWindow? = null,
    val activeRunConfirmed: Boolean = false,
    val migrationPending: Boolean = false,
    val migrationMaskUntilElapsedMillis: Long = 0L,
    val legacyLastActiveWallMillis: Long = 0L
)

internal data class NetworkActivityUpdate(
    val state: NetworkSessionState,
    val classification: NetworkActivityClassification,
    val sessionMinutes: Int,
    val active: Boolean,
    val triggeredStages: List<String>
)
