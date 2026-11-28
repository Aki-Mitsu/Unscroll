package app.unscroll.data.local.preferences

import android.content.Context

internal object OnboardingPreferences {
    private const val FILE = "onboarding_preferences"
    private const val USAGE_ACCESS_SEEN = "usage_access_onboarding_seen"

    fun hasSeenUsageAccess(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(USAGE_ACCESS_SEEN, false)

    fun markUsageAccessSeen(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(USAGE_ACCESS_SEEN, true)
            .apply()
    }
}
