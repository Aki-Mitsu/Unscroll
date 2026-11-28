package app.unscroll.domain.detection

/** User-configurable timing inputs for foreground-app session detection. */
data class DetectionConfig(
    val samplingIntervalSeconds: Int = DEFAULT_SAMPLING_INTERVAL_SECONDS,
    val idleGapMinutes: Int = DEFAULT_IDLE_GAP_MINUTES
) {
    companion object {
        const val DEFAULT_SAMPLING_INTERVAL_SECONDS = 60
        const val DEFAULT_IDLE_GAP_MINUTES = 3
    }
}
