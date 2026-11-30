package app.unscroll.domain.budgets

/**
 * User-selected daily mobile data limits per app and a combined Wi-Fi limit.
 */
data class BudgetConfig(
    val tiktokDailyMb: Int = 250,
    val instagramDailyMb: Int = 150,
    val facebookDailyMb: Int = 150,
    val wifiDailyMb: Int = DEFAULT_WIFI_DAILY_MB,
    val studyZoneEnabled: Boolean = true
) {
    val totalDailyCapMb: Int
        get() = tiktokDailyMb + instagramDailyMb + facebookDailyMb

    val mobileDailyCapMb: Int
        get() = totalDailyCapMb

    val wifiDailyCapMb: Int
        get() = wifiDailyMb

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

    fun withWifiCap(capMb: Int): BudgetConfig =
        copy(wifiDailyMb = capMb.coerceIn(MIN_WIFI_CAP_MB, MAX_WIFI_CAP_MB))

    companion object {
        const val TIKTOK = "tiktok"
        const val INSTAGRAM = "instagram"
        const val FACEBOOK = "facebook"
        const val MIN_APP_CAP_MB = 50
        const val MAX_APP_CAP_MB = 4_000
        const val DEFAULT_WIFI_DAILY_MB = 1_000
        const val MIN_WIFI_CAP_MB = 50
        const val MAX_WIFI_CAP_MB = 10_000
    }
}
