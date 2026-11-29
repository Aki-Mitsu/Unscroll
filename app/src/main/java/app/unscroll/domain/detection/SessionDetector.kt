package app.unscroll.domain.detection

import android.content.Context

internal typealias SessionState = NetworkSessionState

internal data class DetectionUpdate(
    val state: SessionState,
    val sessionMinutes: Int,
    val active: Boolean,
    val classification: NetworkActivityClassification,
    val triggeredStages: List<String>
)

/**
 * Persists the best-effort network-activity session state. Legacy foreground
 * duration is never converted into confirmed network-active time.
 */
internal object SessionDetector {
    private const val FILE = "session_detector_foreground_v2"
    private const val SCHEMA = "network_schema"
    private const val CURRENT_SCHEMA = 3

    // Keys written by the previous foreground-duration detector.
    private const val LEGACY_LAST_ACTIVE = "last_active"
    private const val LEGACY_FIRED_STAGES = "fired_stages"

    private const val ACTIVE_MILLIS = "confirmed_active_millis"
    private const val SESSION_STARTED_ELAPSED = "session_started_elapsed"
    private const val LAST_CONFIRMED_ELAPSED = "last_confirmed_elapsed"
    private const val LAST_CONFIRMED_WALL = "last_confirmed_wall"
    private const val FIRED_STAGES = "network_fired_stages"
    private const val LAST_SNAPSHOT_WALL = "last_snapshot_wall"
    private const val LAST_SNAPSHOT_ELAPSED = "last_snapshot_elapsed"
    private const val LAST_DAY_START = "last_day_start"
    private const val LAST_FOREGROUND = "last_foreground_package"
    private const val PENDING_APP = "pending_app"
    private const val PENDING_START = "pending_start_elapsed"
    private const val PENDING_END = "pending_end_elapsed"
    private const val PENDING_START_WALL = "pending_start_wall"
    private const val PENDING_DURATION = "pending_duration"
    private const val ACTIVE_RUN_CONFIRMED = "active_run_confirmed"
    private const val MIGRATION_MASK_UNTIL = "migration_mask_until"

    private val appKeys = listOf("tiktok", "instagram", "facebook")
    private val stages = setOf(
        NetworkActivityLogic.GENTLE_REMINDER,
        NetworkActivityLogic.FOCUS_ALARM,
        NetworkActivityLogic.BREAK_PROMPT
    )

    fun loadState(context: Context): SessionState {
        val preferences = prefs(context)
        if (preferences.getInt(SCHEMA, 0) < CURRENT_SCHEMA) {
            return SessionState(
                migrationPending = true,
                firedStagesMask = preferences.getInt(LEGACY_FIRED_STAGES, 0),
                legacyLastActiveWallMillis = preferences.getLong(LEGACY_LAST_ACTIVE, 0L)
            )
        }

        val baselines = appKeys.mapNotNull { key ->
            val prefix = "baseline_$key"
            val identity = preferences.getString("${prefix}_identity", null) ?: return@mapNotNull null
            key to NetworkAppBaseline(
                identity = identity,
                localDayStartMillis = preferences.getLong("${prefix}_day", 0L),
                mobile = readCounter(preferences, prefix, "mobile"),
                wifi = readCounter(preferences, prefix, "wifi")
            )
        }.toMap()
        val pendingKey = preferences.getString(PENDING_APP, null)
        val pending = if (pendingKey != null) {
            NetworkActiveWindow(
                appKey = pendingKey,
                startElapsedMillis = preferences.getLong(PENDING_START, 0L),
                endElapsedMillis = preferences.getLong(PENDING_END, 0L),
                startWallMillis = preferences.getLong(PENDING_START_WALL, 0L),
                durationMillis = preferences.getLong(PENDING_DURATION, 0L)
            )
        } else null

        return SessionState(
            baselines = baselines,
            lastSnapshotWallMillis = preferences.getLong(LAST_SNAPSHOT_WALL, 0L),
            lastSnapshotElapsedMillis = preferences.getLong(LAST_SNAPSHOT_ELAPSED, 0L),
            lastDayStartMillis = preferences.getLong(LAST_DAY_START, 0L),
            lastForegroundPackage = preferences.getString(LAST_FOREGROUND, null),
            confirmedActiveMillis = preferences.getLong(ACTIVE_MILLIS, 0L),
            sessionStartedElapsedMillis = preferences.getLong(SESSION_STARTED_ELAPSED, 0L),
            lastConfirmedElapsedMillis = preferences.getLong(LAST_CONFIRMED_ELAPSED, 0L),
            lastConfirmedWallMillis = preferences.getLong(LAST_CONFIRMED_WALL, 0L),
            firedStagesMask = preferences.getInt(FIRED_STAGES, 0),
            pendingWindow = pending,
            activeRunConfirmed = preferences.getBoolean(ACTIVE_RUN_CONFIRMED, false),
            migrationMaskUntilElapsedMillis = preferences.getLong(MIGRATION_MASK_UNTIL, 0L)
        )
    }

    fun saveState(context: Context, state: SessionState) {
        val preferences = prefs(context)
        val editor = preferences.edit()
            .putInt(SCHEMA, CURRENT_SCHEMA)
            .putLong(ACTIVE_MILLIS, state.confirmedActiveMillis)
            .putLong(SESSION_STARTED_ELAPSED, state.sessionStartedElapsedMillis)
            .putLong(LAST_CONFIRMED_ELAPSED, state.lastConfirmedElapsedMillis)
            .putLong(LAST_CONFIRMED_WALL, state.lastConfirmedWallMillis)
            .putInt(FIRED_STAGES, state.firedStagesMask)
            .putLong(LAST_SNAPSHOT_WALL, state.lastSnapshotWallMillis)
            .putLong(LAST_SNAPSHOT_ELAPSED, state.lastSnapshotElapsedMillis)
            .putLong(LAST_DAY_START, state.lastDayStartMillis)
            .putBoolean(ACTIVE_RUN_CONFIRMED, state.activeRunConfirmed)
            .putLong(MIGRATION_MASK_UNTIL, state.migrationMaskUntilElapsedMillis)

        if (state.lastForegroundPackage == null) editor.remove(LAST_FOREGROUND)
        else editor.putString(LAST_FOREGROUND, state.lastForegroundPackage)

        val pending = state.pendingWindow
        if (pending == null) {
            editor.remove(PENDING_APP).remove(PENDING_START).remove(PENDING_END)
                .remove(PENDING_START_WALL).remove(PENDING_DURATION)
        } else {
            editor.putString(PENDING_APP, pending.appKey)
                .putLong(PENDING_START, pending.startElapsedMillis)
                .putLong(PENDING_END, pending.endElapsedMillis)
                .putLong(PENDING_START_WALL, pending.startWallMillis)
                .putLong(PENDING_DURATION, pending.durationMillis)
        }

        appKeys.forEach { key ->
            val prefix = "baseline_$key"
            val baseline = state.baselines[key]
            if (baseline == null) {
                listOf("identity", "day", "mobile_bytes", "mobile_elapsed", "wifi_bytes", "wifi_elapsed")
                    .forEach { editor.remove("${prefix}_$it") }
            } else {
                editor.putString("${prefix}_identity", baseline.identity)
                    .putLong("${prefix}_day", baseline.localDayStartMillis)
                writeCounter(editor, prefix, "mobile", baseline.mobile)
                writeCounter(editor, prefix, "wifi", baseline.wifi)
            }
        }
        editor.apply()
    }

    /** Drop counter baselines on each service start so downtime is never counted as activity. */
    fun prepareForServiceStart(context: Context) {
        val state = loadState(context)
        if (state.migrationPending) return
        saveState(
            context,
            state.copy(
                baselines = emptyMap(),
                lastSnapshotWallMillis = 0L,
                lastSnapshotElapsedMillis = 0L,
                lastDayStartMillis = 0L,
                lastForegroundPackage = null,
                pendingWindow = null,
                activeRunConfirmed = false
            )
        )
    }

    fun evaluate(
        previous: SessionState,
        foregroundPackage: String?,
        foregroundSinceWallMillis: Long,
        snapshot: NetworkActivitySnapshot?,
        wallNowMillis: Long,
        elapsedNowMillis: Long,
        config: DetectionConfig,
        enabledStages: Set<String> = stages,
        diagnostic: ((String) -> Unit)? = null
    ): DetectionUpdate {
        val result = NetworkActivityLogic.evaluate(
            previous = previous,
            foregroundPackage = foregroundPackage,
            foregroundSinceWallMillis = foregroundSinceWallMillis,
            snapshot = snapshot,
            wallNowMillis = wallNowMillis,
            elapsedNowMillis = elapsedNowMillis,
            config = config,
            enabledStages = enabledStages,
            diagnostic = diagnostic
        )
        return DetectionUpdate(
            state = result.state,
            sessionMinutes = result.sessionMinutes,
            active = result.active,
            classification = result.classification,
            triggeredStages = result.triggeredStages
        )
    }

    private fun readCounter(
        preferences: android.content.SharedPreferences,
        prefix: String,
        network: String
    ): NetworkCounterPoint? {
        val bytesKey = "${prefix}_${network}_bytes"
        val elapsedKey = "${prefix}_${network}_elapsed"
        if (!preferences.contains(bytesKey) || !preferences.contains(elapsedKey)) return null
        return NetworkCounterPoint(
            preferences.getLong(bytesKey, 0L),
            preferences.getLong(elapsedKey, 0L)
        )
    }

    private fun writeCounter(
        editor: android.content.SharedPreferences.Editor,
        prefix: String,
        network: String,
        point: NetworkCounterPoint?
    ) {
        val bytesKey = "${prefix}_${network}_bytes"
        val elapsedKey = "${prefix}_${network}_elapsed"
        if (point == null) editor.remove(bytesKey).remove(elapsedKey)
        else editor.putLong(bytesKey, point.bytes).putLong(elapsedKey, point.elapsedRealtimeMillis)
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
