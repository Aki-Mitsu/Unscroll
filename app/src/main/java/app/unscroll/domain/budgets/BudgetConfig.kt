package app.unscroll.domain.budgets

/**
 * User-selected daily mobile data limits for each monitored app.
 */
data class BudgetConfig(
    val tiktokDailyMb: Int = 250,
    val instagramDailyMb: Int = 150,
    val facebookDailyMb: Int = 150,
    val studyZoneEnabled: Boolean = true
) {
    val totalDailyCapMb: Int
        get() = tiktokDailyMb + instagramDailyMb + facebookDailyMb

    val mobileDailyCapMb: Int
        get() = totalDailyCapMb

    fun capFor(app: String): Int = when (app) {
        TIKTOK -> tiktokDailyMb
        INSTAGRAM -> instagramDailyMb
        FACEBOOK -> facebookDailyMb
        else -> 0
    }

    fun mobileCapFor(app: String): Int = capFor(app)

    fun withAppCap(app: String, capMb: Int): BudgetConfig {
        val cap = capMb.coerceIn(MIN_APP_CAP_MB, MAX_APP_CAP_MB)
        return when (app) {
            TIKTOK -> copy(tiktokDailyMb = cap)
            INSTAGRAM -> copy(instagramDailyMb = cap)
            FACEBOOK -> copy(facebookDailyMb = cap)
            else -> this
        }
    }

    companion object {
        const val TIKTOK = "tiktok"
        const val INSTAGRAM = "instagram"
        const val FACEBOOK = "facebook"
        const val MIN_APP_CAP_MB = 50
        const val MAX_APP_CAP_MB = 4_000
    }
}
