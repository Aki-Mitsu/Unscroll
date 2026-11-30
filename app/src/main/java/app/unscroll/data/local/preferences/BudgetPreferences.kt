package app.unscroll.data.local.preferences

import android.content.Context
import app.unscroll.domain.budgets.BudgetConfig

/** Keeps daily budget choices on this device. */
object BudgetPreferences {
    private const val FILE = "budget_settings"
    private const val TIKTOK_CAP = "tiktok_daily_cap_mb"
    private const val INSTAGRAM_CAP = "instagram_daily_cap_mb"
    private const val FACEBOOK_CAP = "facebook_daily_cap_mb"
    private const val WIFI_DAILY_CAP = "wifi_daily_cap_mb"
    private const val STUDY_ZONE_ENABLED = "study_zone_enabled"

    fun load(context: Context): BudgetConfig {
        val preferences = preferences(context)
        return BudgetConfig(
            tiktokDailyMb = preferences.getInt(TIKTOK_CAP, 250).coerceIn(
                BudgetConfig.MIN_APP_CAP_MB,
                BudgetConfig.MAX_APP_CAP_MB
            ),
            instagramDailyMb = preferences.getInt(INSTAGRAM_CAP, 150).coerceIn(
                BudgetConfig.MIN_APP_CAP_MB,
                BudgetConfig.MAX_APP_CAP_MB
            ),
            facebookDailyMb = preferences.getInt(FACEBOOK_CAP, 150).coerceIn(
                BudgetConfig.MIN_APP_CAP_MB,
                BudgetConfig.MAX_APP_CAP_MB
            ),
            wifiDailyMb = preferences.getInt(
                WIFI_DAILY_CAP,
                BudgetConfig.DEFAULT_WIFI_DAILY_MB
            ).coerceIn(BudgetConfig.MIN_WIFI_CAP_MB, BudgetConfig.MAX_WIFI_CAP_MB),
            studyZoneEnabled = preferences.getBoolean(STUDY_ZONE_ENABLED, true)
        )
    }

    fun save(context: Context, config: BudgetConfig) {
        preferences(context).edit()
            .putInt(TIKTOK_CAP, config.tiktokDailyMb)
            .putInt(INSTAGRAM_CAP, config.instagramDailyMb)
            .putInt(FACEBOOK_CAP, config.facebookDailyMb)
            .putInt(WIFI_DAILY_CAP, config.wifiDailyMb.coerceIn(
                BudgetConfig.MIN_WIFI_CAP_MB,
                BudgetConfig.MAX_WIFI_CAP_MB
            ))
            .putBoolean(STUDY_ZONE_ENABLED, config.studyZoneEnabled)
            .apply()
    }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
