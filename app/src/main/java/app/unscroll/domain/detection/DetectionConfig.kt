package app.unscroll.domain.detection

/** User-configurable sampling and idle-gap inputs for network-confirmed sessions. */
data class DetectionConfig(
    val samplingIntervalSeconds: Int = DEFAULT_SAMPLING_INTERVAL_SECONDS,
    val idleGapMinutes: Int = DEFAULT_IDLE_GAP_MINUTES,
    val activityThresholdKbPerMinute: Int = DEFAULT_ACTIVITY_THRESHOLD_KB_PER_MINUTE
) {
    companion object {
        const val DEFAULT_SAMPLING_INTERVAL_SECONDS = 60
        const val DEFAULT_IDLE_GAP_MINUTES = 3
        const val DEFAULT_ACTIVITY_THRESHOLD_KB_PER_MINUTE = 200
    }
}
