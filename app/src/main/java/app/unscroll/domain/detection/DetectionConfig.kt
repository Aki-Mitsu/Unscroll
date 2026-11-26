package app.unscroll.domain.detection

/**
 * User-configurable inputs for the session detector.
 * The monitoring engine can consume this shared configuration when it is added.
 */
data class DetectionConfig(
    val activeRateKbPerMinute: Int = DEFAULT_ACTIVE_RATE_KB_PER_MINUTE,
    val samplingIntervalSeconds: Int = DEFAULT_SAMPLING_INTERVAL_SECONDS,
    val idleGapMinutes: Int = DEFAULT_IDLE_GAP_MINUTES
) {
    companion object {
        const val DEFAULT_ACTIVE_RATE_KB_PER_MINUTE = 200
        const val DEFAULT_SAMPLING_INTERVAL_SECONDS = 60
        const val DEFAULT_IDLE_GAP_MINUTES = 3
    }
}
