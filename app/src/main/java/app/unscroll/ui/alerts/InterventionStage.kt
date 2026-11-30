package app.unscroll.ui.alerts

/** The three reusable intervention presentations. IDs are also used in notification intents. */
internal object InterventionIntent {
    const val EXTRA_INTERVENTION_STAGE = "app.unscroll.extra.INTERVENTION_STAGE"
    const val EXTRA_SHOW_BREAK_INTERVENTION = "app.unscroll.extra.SHOW_BREAK_INTERVENTION"
    const val EXTRA_GUIDED_DEMO = "app.unscroll.extra.GUIDED_DEMO"
    const val EXTRA_GUIDED_DEMO_RUN_ID = "app.unscroll.extra.GUIDED_DEMO_RUN_ID"
}

internal enum class InterventionStage(
    val id: String,
    val minutes: Int
) {
    GENTLE_REMINDER("gentle_reminder", 15),
    FRICTION_ALARM("friction_alarm", 25),
    FULL_BREAK("full_break", 35);

    companion object {
        fun fromId(id: String?): InterventionStage? = entries.firstOrNull { it.id == id }
    }
}

/**
 * UI input for a production intervention or a Guided Demo presentation.
 * Optional readings stay absent unless a caller can provide real measurements.
 */
internal data class InterventionPresentation(
    val stage: InterventionStage,
    val appName: String? = null,
    val sessionDurationMillis: Long? = null,
    val networkBytes: Long? = null,
    val guidedDemo: Boolean = false
)
