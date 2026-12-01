package app.unscroll.data.local.preferences

import android.content.Context

internal object OnboardingPreferences {
    private const val FILE = "onboarding_preferences"
    private const val USAGE_ACCESS_SEEN = "usage_access_onboarding_seen"
    private const val WELCOME_SEEN = "welcome_onboarding_seen"
    private const val INITIAL_CONFIGURATION_SEEN = "initial_configuration_seen"

    fun hasSeenWelcome(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(WELCOME_SEEN, false)

    fun markWelcomeSeen(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(WELCOME_SEEN, true)
            .apply()
    }

    fun hasSeenUsageAccess(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(USAGE_ACCESS_SEEN, false)

    fun markUsageAccessSeen(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(USAGE_ACCESS_SEEN, true)
            .apply()
    }

    fun hasSeenInitialConfiguration(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getBoolean(INITIAL_CONFIGURATION_SEEN, false)

    fun markInitialConfigurationSeen(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(INITIAL_CONFIGURATION_SEEN, true)
            .apply()
    }
}
