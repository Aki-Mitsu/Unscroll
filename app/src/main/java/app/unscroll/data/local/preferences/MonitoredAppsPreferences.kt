package app.unscroll.data.local.preferences

import android.content.Context

/**
 * Local selection used for foreground attribution, network session detection, and budget alerts.
 * Enabled by default to preserve the app's previous behavior.
 */
internal object MonitoredAppsPreferences {
    const val TIKTOK = "tiktok"
    const val INSTAGRAM = "instagram"
    const val FACEBOOK = "facebook"
    val allKeys = listOf(TIKTOK, INSTAGRAM, FACEBOOK)

    private const val FILE = "monitored_apps"

    fun isEnabled(context: Context, appKey: String): Boolean =
        if (appKey in allKeys) preferences(context).getBoolean(appKey, true) else false

    fun setEnabled(context: Context, appKey: String, enabled: Boolean) {
        if (appKey in allKeys) preferences(context).edit().putBoolean(appKey, enabled).apply()
    }

    fun enabledKeys(context: Context): Set<String> =
        allKeys.filterTo(mutableSetOf()) { isEnabled(context, it) }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
