package app.unscroll.data.local.preferences

import android.content.Context

internal enum class MonitoredPackageClassification {
    SUPPORTED_AND_ENABLED,
    SUPPORTED_BUT_DISABLED,
    UNLISTED,
    NO_FOREGROUND,
    UNAVAILABLE
}

/**
 * Local selection and package identity used for foreground attribution,
 * network session detection, and budget alerts.
 */
internal object MonitoredAppsPreferences {
    const val TIKTOK = "tiktok"
    const val INSTAGRAM = "instagram"
    const val FACEBOOK = "facebook"
    val allKeys = listOf(TIKTOK, INSTAGRAM, FACEBOOK)

    private const val FILE = "monitored_apps"

    private val packageNamesByKey = mapOf(
        TIKTOK to listOf(
            "com.zhiliaoapp.musically",
            "com.zhiliaoapp.musically.go",
            "com.ss.android.ugc.trill"
        ),
        INSTAGRAM to listOf("com.instagram.android", "com.instagram.lite"),
        FACEBOOK to listOf("com.facebook.katana", "com.facebook.lite")
    )

    fun isEnabled(context: Context, appKey: String): Boolean =
        if (appKey in allKeys) preferences(context).getBoolean(appKey, true) else false

    fun setEnabled(context: Context, appKey: String, enabled: Boolean) {
        if (appKey in allKeys) preferences(context).edit().putBoolean(appKey, enabled).apply()
    }

    fun enabledKeys(context: Context): Set<String> =
        allKeys.filterTo(mutableSetOf()) { isEnabled(context, it) }

    fun packageNamesFor(appKey: String): List<String> = packageNamesByKey[appKey].orEmpty()

    fun appKeyForPackage(packageName: String): String? =
        packageNamesByKey.entries.firstOrNull { packageName in it.value }?.key

    fun classifyPackage(
        packageName: String?,
        enabledAppKeys: Set<String>
    ): MonitoredPackageClassification {
        if (packageName == null) return MonitoredPackageClassification.NO_FOREGROUND
        val appKey = appKeyForPackage(packageName)
            ?: return MonitoredPackageClassification.UNLISTED
        return if (appKey in enabledAppKeys) {
            MonitoredPackageClassification.SUPPORTED_AND_ENABLED
        } else {
            MonitoredPackageClassification.SUPPORTED_BUT_DISABLED
        }
    }

    fun classifyPackage(
        context: Context,
        packageName: String?
    ): MonitoredPackageClassification =
        classifyPackage(packageName, enabledKeys(context))

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
