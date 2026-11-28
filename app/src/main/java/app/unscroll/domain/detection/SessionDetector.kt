package app.unscroll.domain.detection

import android.content.Context

internal data class SessionState(
    val startedAtMillis: Long = 0L,
    val lastActiveAtMillis: Long = 0L,
    val firedStagesMask: Int = 0
)

internal data class DetectionUpdate(
    val state: SessionState,
    val sessionMinutes: Int,
    val active: Boolean,
    val triggeredStages: List<String>
)

/** Estimates sessions from sampled foreground-app events, not coarse byte deltas. */
internal object SessionDetector {
    private const val FILE = "session_detector_foreground_v2"
    private const val SESSION_START = "session_start"
    private const val LAST_ACTIVE = "last_active"
    private const val FIRED_STAGES = "fired_stages"

    private data class AlertStage(val minutes: Int, val preference: String, val bit: Int)

    private val stages = listOf(
        AlertStage(15, "gentle_reminder_enabled", 1),
        AlertStage(25, "focus_alarm_enabled", 2),
        AlertStage(35, "break_prompt_enabled", 4)
    )

    fun loadState(context: Context): SessionState {
        val preferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return SessionState(
            startedAtMillis = preferences.getLong(SESSION_START, 0L),
            lastActiveAtMillis = preferences.getLong(LAST_ACTIVE, 0L),
            firedStagesMask = preferences.getInt(FIRED_STAGES, 0)
        )
    }

    fun saveState(context: Context, state: SessionState) {
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putLong(SESSION_START, state.startedAtMillis)
            .putLong(LAST_ACTIVE, state.lastActiveAtMillis)
            .putInt(FIRED_STAGES, state.firedStagesMask)
            .apply()
    }

    fun evaluate(
        previous: SessionState,
        trackedAppInForeground: Boolean,
        now: Long,
        config: DetectionConfig,
        foregroundSinceMillis: Long = 0L,
        enabledStages: Set<String> = stages.map { it.preference }.toSet()
    ): DetectionUpdate {
        val clockReset = now < previous.startedAtMillis || now < previous.lastActiveAtMillis
        var startedAt = if (clockReset) 0L else previous.startedAtMillis
        var lastActiveAt = if (clockReset) 0L else previous.lastActiveAtMillis
        var firedMask = if (clockReset) 0 else previous.firedStagesMask
        val idleGapMillis = config.idleGapMinutes * 60_000L

        if (trackedAppInForeground) {
            val sessionExpired = lastActiveAt == 0L || now - lastActiveAt > idleGapMillis
            if (startedAt == 0L || sessionExpired) {
                startedAt = foregroundSinceMillis.takeIf { it in 1..now } ?: now
                firedMask = 0
            }
            lastActiveAt = now
        } else if (lastActiveAt > 0L && now - lastActiveAt > idleGapMillis) {
            startedAt = 0L
            lastActiveAt = 0L
            firedMask = 0
        }

        val sessionMinutes = if (
            startedAt > 0L && lastActiveAt > 0L && now - lastActiveAt <= idleGapMillis
        ) {
            ((now - startedAt) / 60_000L).toInt().coerceAtLeast(0)
        } else {
            0
        }

        val triggered = if (trackedAppInForeground) {
            stages.filter { stage ->
                stage.preference in enabledStages &&
                    sessionMinutes >= stage.minutes &&
                    firedMask and stage.bit == 0
            }.onEach { stage -> firedMask = firedMask or stage.bit }
                .map { it.preference }
        } else {
            emptyList()
        }

        val state = SessionState(startedAt, lastActiveAt, firedMask)
        return DetectionUpdate(state, sessionMinutes, trackedAppInForeground, triggered)
    }
}
