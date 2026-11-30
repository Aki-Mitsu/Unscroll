package app.unscroll.data.local.preferences

import android.content.Context

internal object MonitoringPreferences {
    private const val FILE = "monitoring_status"
    private const val RUNNING = "monitoring_running"
    private const val SESSION_MINUTES = "session_minutes"
    private const val ACTIVE = "session_active"
    private const val COUNTING = "session_counting"
    private const val SAMPLED_AT = "sampled_at"
    private const val TOTAL_BYTES = "total_bytes"
    private const val MOBILE_BYTES = "mobile_bytes"
    private const val WIFI_BYTES = "wifi_bytes"
    private const val STATUS = "monitoring_status_message"

    fun isRunning(context: Context): Boolean = prefs(context).getBoolean(RUNNING, false)
    fun setRunning(context: Context, running: Boolean) {
        prefs(context).edit()
            .putBoolean(RUNNING, running)
            .putBoolean(COUNTING, false)
            .apply()
        if (!running) setStatus(context, "Monitoring is stopped.")
    }
    fun sessionMinutes(context: Context): Int = prefs(context).getInt(SESSION_MINUTES, 0)
    fun isActive(context: Context): Boolean = prefs(context).getBoolean(ACTIVE, false)
    fun isCounting(context: Context): Boolean = prefs(context).getBoolean(COUNTING, false)
    fun sampledAt(context: Context): Long = prefs(context).getLong(SAMPLED_AT, 0L)
    fun totalBytes(context: Context): Long = prefs(context).getLong(TOTAL_BYTES, 0L)
    fun mobileBytes(context: Context): Long = prefs(context).getLong(MOBILE_BYTES, 0L)
    fun wifiBytes(context: Context): Long = prefs(context).getLong(WIFI_BYTES, 0L)
    fun status(context: Context): String = prefs(context).getString(STATUS, "") ?: ""
    fun setStatus(context: Context, message: String) {
        prefs(context).edit().putString(STATUS, message).apply()
    }

    fun updateSession(
        context: Context,
        sessionMinutes: Int,
        active: Boolean,
        counting: Boolean,
        sampledAt: Long
    ) {
        prefs(context).edit()
            .putInt(SESSION_MINUTES, sessionMinutes)
            .putBoolean(ACTIVE, active)
            .putBoolean(COUNTING, counting)
            .putLong(SAMPLED_AT, sampledAt)
            .apply()
    }

    fun updateSample(context: Context, sessionMinutes: Int, active: Boolean, sampledAt: Long, total: Long, mobile: Long, wifi: Long) {
        prefs(context).edit()
            .putInt(SESSION_MINUTES, sessionMinutes)
            .putBoolean(ACTIVE, active)
            .putLong(SAMPLED_AT, sampledAt)
            .putLong(TOTAL_BYTES, total)
            .putLong(MOBILE_BYTES, mobile)
            .putLong(WIFI_BYTES, wifi)
            .apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
