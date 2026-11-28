package app.unscroll.domain.detection

import android.content.Context

internal data class DetectionUpdate(
    val sessionMinutes: Int,
    val active: Boolean,
    val triggeredStages: List<String>
)

internal object SessionDetector {
    private const val FILE = "session_detector"
    private const val LAST_BYTES = "last_bytes"
    private const val LAST_SAMPLE = "last_sample"
    private const val SESSION_START = "session_start"
    private const val LAST_ACTIVE = "last_active"
    private const val FIRED_STAGES = "fired_stages"

    fun evaluate(
        context: Context,
        totalBytes: Long,
        now: Long,
        config: DetectionConfig
    ): DetectionUpdate {
        val preferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val previousBytes = preferences.getLong(LAST_BYTES, -1L)
        val previousSample = preferences.getLong(LAST_SAMPLE, 0L)
        var sessionStart = preferences.getLong(SESSION_START, 0L)
        var lastActive = preferences.getLong(LAST_ACTIVE, 0L)
        var fired = preferences.getInt(FIRED_STAGES, 0)

        val elapsed = now - previousSample
        val delta = if (previousBytes >= 0L && totalBytes >= previousBytes) totalBytes - previousBytes else 0L
        val minimumElapsed = config.samplingIntervalSeconds * 500L
        val maximumElapsed = maxOf(5 * 60_000L, config.samplingIntervalSeconds * 3_000L)
        val rateKbPerMinute = if (elapsed in minimumElapsed..maximumElapsed) {
            delta * 60_000.0 / elapsed / 1024.0
        } else 0.0
        val active = rateKbPerMinute >= config.activeRateKbPerMinute

        if (active) {
            if (sessionStart == 0L || (lastActive > 0L && now - lastActive > config.idleGapMinutes * 60_000L)) {
                sessionStart = now
                fired = 0
            }
            lastActive = now
        } else if (lastActive > 0L && now - lastActive > config.idleGapMinutes * 60_000L) {
            sessionStart = 0L
            lastActive = 0L
            fired = 0
        }

        val minutes = if (sessionStart > 0L && lastActive > 0L) {
            ((now - sessionStart) / 60_000L).toInt().coerceAtLeast(0)
        } else 0
        val stages = listOf(
            AlertStage(15, AlertPreferencesCompat.GENTLE, 1),
            AlertStage(25, AlertPreferencesCompat.ALARM, 2),
            AlertStage(35, AlertPreferencesCompat.BREAK, 4)
        )
        val triggered = stages.filter { stage ->
            minutes >= stage.minutes && fired and stage.bit == 0
        }.map { it.preference }.also { newlyFired ->
            stages.filter { it.preference in newlyFired }.forEach { fired = fired or it.bit }
        }

        preferences.edit()
            .putLong(LAST_BYTES, totalBytes)
            .putLong(LAST_SAMPLE, now)
            .putLong(SESSION_START, sessionStart)
            .putLong(LAST_ACTIVE, lastActive)
            .putInt(FIRED_STAGES, fired)
            .apply()

        return DetectionUpdate(minutes, active, triggered)
    }

    private data class AlertStage(val minutes: Int, val preference: String, val bit: Int)

    private object AlertPreferencesCompat {
        const val GENTLE = "gentle_reminder_enabled"
        const val ALARM = "focus_alarm_enabled"
        const val BREAK = "break_prompt_enabled"
    }
}
