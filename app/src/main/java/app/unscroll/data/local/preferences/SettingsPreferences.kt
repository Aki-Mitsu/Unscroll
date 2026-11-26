package app.unscroll.data.local.preferences

import android.content.Context
import app.unscroll.domain.detection.DetectionConfig

/** Stores monitoring preferences on-device and exposes one shared configuration to the app. */
object SettingsPreferences {
    private const val FILE_NAME = "monitoring_settings"
    private const val KEY_ACTIVE_RATE = "active_rate_kb_per_minute"
    private const val KEY_SAMPLING_INTERVAL = "sampling_interval_seconds"
    private const val KEY_IDLE_GAP = "idle_gap_minutes"

    fun load(context: Context): DetectionConfig {
        val preferences = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        return DetectionConfig(
            activeRateKbPerMinute = preferences.getInt(
                KEY_ACTIVE_RATE,
                DetectionConfig.DEFAULT_ACTIVE_RATE_KB_PER_MINUTE
            ).coerceIn(50, 1_000),
            samplingIntervalSeconds = preferences.getInt(
                KEY_SAMPLING_INTERVAL,
                DetectionConfig.DEFAULT_SAMPLING_INTERVAL_SECONDS
            ).coerceIn(15, 300),
            idleGapMinutes = preferences.getInt(
                KEY_IDLE_GAP,
                DetectionConfig.DEFAULT_IDLE_GAP_MINUTES
            ).coerceIn(1, 15)
        )
    }

    fun save(context: Context, config: DetectionConfig) {
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_ACTIVE_RATE, config.activeRateKbPerMinute.coerceIn(50, 1_000))
            .putInt(KEY_SAMPLING_INTERVAL, config.samplingIntervalSeconds.coerceIn(15, 300))
            .putInt(KEY_IDLE_GAP, config.idleGapMinutes.coerceIn(1, 15))
            .apply()
    }
}
