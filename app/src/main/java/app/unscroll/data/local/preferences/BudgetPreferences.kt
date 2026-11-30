package app.unscroll.data.local.preferences

import android.content.Context
import app.unscroll.domain.budgets.BudgetConfig

/** Keeps daily budget choices on this device. */
object BudgetPreferences {
    private const val FILE = "budget_settings"
    private const val TIKTOK_CAP = "tiktok_daily_cap_mb"
    private const val INSTAGRAM_CAP = "instagram_daily_cap_mb"
    private const val FACEBOOK_CAP = "facebook_daily_cap_mb"
    private const val LEGACY_WIFI_DAILY_CAP = "wifi_daily_cap_mb"
    private const val LEGACY_DEFAULT_WIFI_DAILY_MB = 1_000
    private const val TIKTOK_WIFI_CAP = "tiktok_wifi_daily_cap_mb"
    private const val INSTAGRAM_WIFI_CAP = "instagram_wifi_daily_cap_mb"
    private const val FACEBOOK_WIFI_CAP = "facebook_wifi_daily_cap_mb"
    private const val STUDY_ZONE_ENABLED = "study_zone_enabled"
    private const val LAST_UPDATED_AT = "budgets_last_updated_at"

    fun load(context: Context): BudgetConfig {
        val preferences = preferences(context)
        val legacyWifiMb = preferences.getInt(
            LEGACY_WIFI_DAILY_CAP,
            LEGACY_DEFAULT_WIFI_DAILY_MB
        ).coerceAtLeast(BudgetConfig.MIN_APP_CAP_MB * 3)
        val legacyTikTokWifiMb = (legacyWifiMb / 2)
            .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB)
        val legacyInstagramWifiMb = (legacyWifiMb / 4)
            .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB)
        val legacyFacebookWifiMb = (legacyWifiMb - legacyTikTokWifiMb - legacyInstagramWifiMb)
            .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB)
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
            tiktokWifiDailyMb = preferences.getInt(TIKTOK_WIFI_CAP, legacyTikTokWifiMb)
                .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB),
            instagramWifiDailyMb = preferences.getInt(INSTAGRAM_WIFI_CAP, legacyInstagramWifiMb)
                .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB),
            facebookWifiDailyMb = preferences.getInt(FACEBOOK_WIFI_CAP, legacyFacebookWifiMb)
                .coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB),
            studyZoneEnabled = preferences.getBoolean(STUDY_ZONE_ENABLED, true)
        )
    }

    fun lastUpdatedAtMillis(context: Context): Long? =
        preferences(context).getLong(LAST_UPDATED_AT, 0L).takeIf { it > 0L }

    fun save(context: Context, config: BudgetConfig) {
        preferences(context).edit()
            .putInt(TIKTOK_CAP, config.tiktokDailyMb)
            .putInt(INSTAGRAM_CAP, config.instagramDailyMb)
            .putInt(FACEBOOK_CAP, config.facebookDailyMb)
            .remove(LEGACY_WIFI_DAILY_CAP)
            .putInt(TIKTOK_WIFI_CAP, config.tiktokWifiDailyMb.coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB))
            .putInt(INSTAGRAM_WIFI_CAP, config.instagramWifiDailyMb.coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB))
            .putInt(FACEBOOK_WIFI_CAP, config.facebookWifiDailyMb.coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB))
            .putBoolean(STUDY_ZONE_ENABLED, config.studyZoneEnabled)
            .putLong(LAST_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
