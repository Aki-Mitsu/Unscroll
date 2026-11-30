package app.unscroll.alerts

import android.content.Context
import android.os.SystemClock
import app.unscroll.ui.alerts.InterventionStage
import java.util.UUID

internal data class GuidedDemoSessionState(
    val runId: Long = 0L,
    val startedAtElapsedMillis: Long = 0L,
    val attemptedStagesMask: Int = 0,
    val active: Boolean = false,
    val completed: Boolean = false,
    val interrupted: Boolean = false,
    val lastError: String? = null
) {
    fun elapsedMillis(nowElapsedMillis: Long = SystemClock.elapsedRealtime()): Long =
        if (runId == 0L) 0L else (nowElapsedMillis - startedAtElapsedMillis).coerceAtLeast(0L)
}

/** Stores only guided-demo state; it never reads or writes monitoring/session preferences. */
internal object GuidedDemoSession {
    private const val PREFS = "guided_demo_session"
    private const val KEY_RUN_ID = "run_id"
    private const val KEY_STARTED = "started_elapsed"
    private const val KEY_MASK = "attempted_mask"
    private const val KEY_ACTIVE = "active"
    private const val KEY_COMPLETED = "completed"
    private const val KEY_INTERRUPTED = "interrupted"
    private const val KEY_ERROR = "last_error"
    private const val KEY_PROCESS = "process_token"
    private val processToken = UUID.randomUUID().toString()

    fun load(context: Context): GuidedDemoSessionState {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_ACTIVE, false) &&
            prefs.getString(KEY_PROCESS, null) != processToken
        ) {
            GuidedDemoNotifications.cancelAll(context)
            val interrupted = GuidedDemoSessionState(
                runId = prefs.getLong(KEY_RUN_ID, 0L),
                startedAtElapsedMillis = prefs.getLong(KEY_STARTED, 0L),
                attemptedStagesMask = prefs.getInt(KEY_MASK, 0),
                interrupted = true,
                lastError = "The app closed during this demo. It did not finish."
            )
            write(context, interrupted)
            return interrupted
        }
        return read(prefs)
    }

    fun start(context: Context): GuidedDemoSessionState {
        val state = GuidedDemoSessionState(
            runId = System.currentTimeMillis().coerceAtLeast(1L),
            startedAtElapsedMillis = SystemClock.elapsedRealtime(),
            active = true
        )
        write(context, state)
        return state
    }

    fun markAttempt(
        context: Context,
        stage: InterventionStage,
        error: String?
    ): GuidedDemoSessionState {
        val current = read(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
        if (!current.active) return current
        val updated = current.copy(
            attemptedStagesMask = current.attemptedStagesMask or (1 shl stage.ordinal),
            active = stage != InterventionStage.FULL_BREAK,
            completed = stage == InterventionStage.FULL_BREAK,            lastError = error ?: current.lastError
        )
        write(context, updated)
        return updated
    }

    fun stop(context: Context): GuidedDemoSessionState {
        GuidedDemoNotifications.cancelAll(context)
        val stopped = GuidedDemoSessionState()
        write(context, stopped)
        return stopped
    }

    fun interrupt(context: Context): GuidedDemoSessionState {
        val current = read(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
        if (!current.active) return current
        GuidedDemoNotifications.cancelAll(context)
        val interrupted = current.copy(
            active = false,
            interrupted = true,
            lastError = "The app was closed during this demo. It did not finish."
        )
        write(context, interrupted)
        return interrupted
    }

    fun matchesRun(context: Context, runId: Long): Boolean {
        val state = read(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE))
        return runId > 0L && state.runId == runId && !state.interrupted
    }

    private fun read(prefs: android.content.SharedPreferences) = GuidedDemoSessionState(
        runId = prefs.getLong(KEY_RUN_ID, 0L),
        startedAtElapsedMillis = prefs.getLong(KEY_STARTED, 0L),
        attemptedStagesMask = prefs.getInt(KEY_MASK, 0),
        active = prefs.getBoolean(KEY_ACTIVE, false),
        completed = prefs.getBoolean(KEY_COMPLETED, false),
        interrupted = prefs.getBoolean(KEY_INTERRUPTED, false),
        lastError = prefs.getString(KEY_ERROR, null)
    )

    private fun write(context: Context, state: GuidedDemoSessionState) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_RUN_ID, state.runId)
            .putLong(KEY_STARTED, state.startedAtElapsedMillis)
            .putInt(KEY_MASK, state.attemptedStagesMask)
            .putBoolean(KEY_ACTIVE, state.active)
            .putBoolean(KEY_COMPLETED, state.completed)
            .putBoolean(KEY_INTERRUPTED, state.interrupted)
            .putString(KEY_ERROR, state.lastError)
            .putString(KEY_PROCESS, if (state.active) processToken else null)
            .apply()
    }
}
