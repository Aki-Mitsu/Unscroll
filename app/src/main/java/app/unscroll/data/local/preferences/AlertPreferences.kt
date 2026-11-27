package app.unscroll.data.local.preferences

import android.content.Context

object AlertPreferences {
    private const val FILE = "alert_settings"
    private const val REMINDER = "gentle_reminder_enabled"
    private const val ALARM = "focus_alarm_enabled"
    private const val BREAK = "break_prompt_enabled"
    private const val TEST_AT = "test_reminder_at"

    fun enabled(context: Context, stage: String): Boolean =
        prefs(context).getBoolean(stage, true)

    fun setEnabled(context: Context, stage: String, enabled: Boolean) {
        prefs(context).edit().putBoolean(stage, enabled).apply()
    }

    fun testReminderAt(context: Context): Long = prefs(context).getLong(TEST_AT, 0L)

    fun setTestReminderAt(context: Context, time: Long) {
        prefs(context).edit().putLong(TEST_AT, time).apply()
    }

    fun clearTestReminder(context: Context) {
        prefs(context).edit().remove(TEST_AT).apply()
    }

    fun stages() = listOf(REMINDER, ALARM, BREAK)

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    const val GENTLE_REMINDER = REMINDER
    const val FOCUS_ALARM = ALARM
    const val BREAK_PROMPT = BREAK
}