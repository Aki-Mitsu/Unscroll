package app.unscroll.domain.budgets

/**
 * User-selected daily limits. Usage readings are supplied by the monitor when it is implemented.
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
        get() = mobileCapFor(TIKTOK) + mobileCapFor(INSTAGRAM) + mobileCapFor(FACEBOOK)

    val wifiDailyCapMb: Int
        get() = totalDailyCapMb - mobileDailyCapMb

    val studyZoneWifiCapMb: Int
        get() = if (studyZoneEnabled) wifiDailyCapMb / 2 else wifiDailyCapMb

    fun capFor(app: String): Int = when (app) {
        TIKTOK -> tiktokDailyMb
        INSTAGRAM -> instagramDailyMb
        FACEBOOK -> facebookDailyMb
        else -> 0
    }

    fun mobileCapFor(app: String): Int = when (app) {
        TIKTOK -> roundedShare(tiktokDailyMb, 3, 10)
        INSTAGRAM -> roundedShare(instagramDailyMb, 1, 3)
        FACEBOOK -> roundedShare(facebookDailyMb, 1, 6)
        else -> 0
    }

    fun wifiCapFor(app: String): Int = capFor(app) - mobileCapFor(app)

    fun withAppCap(app: String, capMb: Int): BudgetConfig {
        val cap = capMb.coerceIn(MIN_APP_CAP_MB, MAX_APP_CAP_MB)
        return when (app) {
            TIKTOK -> copy(tiktokDailyMb = cap)
            INSTAGRAM -> copy(instagramDailyMb = cap)
            FACEBOOK -> copy(facebookDailyMb = cap)
            else -> this
        }
    }

    private fun roundedShare(total: Int, numerator: Int, denominator: Int): Int =
        (total * numerator + denominator / 2) / denominator

    companion object {
        const val TIKTOK = "tiktok"
        const val INSTAGRAM = "instagram"
        const val FACEBOOK = "facebook"
        const val MIN_APP_CAP_MB = 50
        const val MAX_APP_CAP_MB = 500
    }
}
