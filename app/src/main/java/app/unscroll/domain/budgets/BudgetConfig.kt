package app.unscroll.domain.budgets

/**
 * User-selected daily cellular and Wi-Fi limits for each app.
 */
data class BudgetConfig(
    val tiktokDailyMb: Int = 250,
    val instagramDailyMb: Int = 150,
    val facebookDailyMb: Int = 150,
    val tiktokWifiDailyMb: Int = DEFAULT_TIKTOK_WIFI_DAILY_MB,
    val instagramWifiDailyMb: Int = DEFAULT_INSTAGRAM_WIFI_DAILY_MB,
    val facebookWifiDailyMb: Int = DEFAULT_FACEBOOK_WIFI_DAILY_MB,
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

    fun wifiCapFor(app: String): Int = when (app) {
        TIKTOK -> tiktokWifiDailyMb
        INSTAGRAM -> instagramWifiDailyMb
        FACEBOOK -> facebookWifiDailyMb
        else -> 0
    }

    fun withAppWifiCap(app: String, capMb: Int): BudgetConfig {
        val cap = capMb.coerceIn(MIN_APP_CAP_MB, MAX_APP_CAP_MB)
        return when (app) {
            TIKTOK -> copy(tiktokWifiDailyMb = cap)
            INSTAGRAM -> copy(instagramWifiDailyMb = cap)
            FACEBOOK -> copy(facebookWifiDailyMb = cap)
            else -> this
        }
    }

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
        const val DEFAULT_TIKTOK_WIFI_DAILY_MB = 500
        const val DEFAULT_INSTAGRAM_WIFI_DAILY_MB = 250
        const val DEFAULT_FACEBOOK_WIFI_DAILY_MB = 250
    }
}
