package app.unscroll.ui.alerts

/** Pure timing rules for the manual demonstration; these are not production intervention thresholds. */
internal object GuidedDemoTimeline {
    const val TOTAL_DURATION_MILLIS = 45_000L
    private val milestones = listOf(
        15_000L to InterventionStage.GENTLE_REMINDER,
        30_000L to InterventionStage.FRICTION_ALARM,
        45_000L to InterventionStage.FULL_BREAK
    )

    fun dueStages(elapsedMillis: Long, deliveredMask: Int): List<InterventionStage> =
        milestones.mapNotNull { (atMillis, stage) ->
            stage.takeIf { elapsedMillis >= atMillis && deliveredMask and mask(it) == 0 }
        }

    fun currentStage(elapsedMillis: Long, deliveredMask: Int): InterventionStage? =
        milestones.firstOrNull { (atMillis, stage) ->
            elapsedMillis < atMillis || deliveredMask and mask(stage) == 0
        }?.second

    fun progress(elapsedMillis: Long): Float =
        elapsedMillis.coerceIn(0L, TOTAL_DURATION_MILLIS).toFloat() / TOTAL_DURATION_MILLIS

    private fun mask(stage: InterventionStage) = 1 shl stage.ordinal
}
