package app.unscroll.data.local.preferences

import android.content.Context
import app.unscroll.domain.detection.DetectionConfig

/** Stores session sampling interval and idle-gap preferences on-device. */
object SettingsPreferences {
    private const val FILE_NAME = "monitoring_settings"
    private const val KEY_SAMPLING_INTERVAL = "sampling_interval_seconds"
    private const val KEY_IDLE_GAP = "idle_gap_minutes"
    private const val KEY_ACTIVITY_THRESHOLD = "activity_threshold_kb_per_minute"

    fun load(context: Context): DetectionConfig {
        val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        return DetectionConfig(
            samplingIntervalSeconds = preferences.getInt(
                KEY_SAMPLING_INTERVAL,
                DetectionConfig.DEFAULT_SAMPLING_INTERVAL_SECONDS
            ).coerceIn(15, 300),
            idleGapMinutes = preferences.getInt(
                KEY_IDLE_GAP,
                DetectionConfig.DEFAULT_IDLE_GAP_MINUTES
            ).coerceIn(1, 15),
            activityThresholdKbPerMinute = preferences.getInt(
                KEY_ACTIVITY_THRESHOLD,
                DetectionConfig.DEFAULT_ACTIVITY_THRESHOLD_KB_PER_MINUTE
            ).coerceIn(50, 1_000)
        )
    }

    fun save(context: Context, config: DetectionConfig) {
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SAMPLING_INTERVAL, config.samplingIntervalSeconds.coerceIn(15, 300))
            .putInt(KEY_IDLE_GAP, config.idleGapMinutes.coerceIn(1, 15))
            .putInt(KEY_ACTIVITY_THRESHOLD, config.activityThresholdKbPerMinute.coerceIn(50, 1_000))
            .apply()
    }
}
