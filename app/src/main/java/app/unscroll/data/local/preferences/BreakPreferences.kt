package app.unscroll.data.local.preferences

import android.content.Context

internal object BreakPreferences {
    private const val FILE = "break_preferences"
    private const val BREAK_ENDS_AT = "break_ends_at"
    private const val BREAK_DURATION_MILLIS = 5 * 60 * 1_000L

    fun endAtMillis(context: Context): Long =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getLong(BREAK_ENDS_AT, 0L)

    fun start(context: Context, nowMillis: Long = System.currentTimeMillis()): Long {
        val endAt = nowMillis + BREAK_DURATION_MILLIS
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .putLong(BREAK_ENDS_AT, endAt)
            .apply()
        return endAt
    }

    fun clear(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit()
            .remove(BREAK_ENDS_AT)
            .apply()
    }
}
