package app.unscroll.alerts

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import app.unscroll.MainActivity
import app.unscroll.R
import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.ui.alerts.InterventionStage
import app.unscroll.ui.alerts.InterventionIntent

internal object SessionAlertNotifier {
    private const val CHANNEL_ID = "unscroll_session_alerts"
    private const val FRICTION_CHANNEL_ID = "unscroll_friction_alarm_v1"
    private const val BREAK_CHANNEL_ID = "unscroll_full_break_v1"
    private const val TEST_NOTIFICATION_BASE = 680
    private const val REQUEST_SNOOZE_BASE = 780

    fun canPostNotifications(context: Context, stageKey: String? = null): Boolean {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return false

        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !manager.areNotificationsEnabled()) {
            return false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && stageKey != null) {
            val channel = manager.getNotificationChannel(notificationChannelId(stageKey))
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    /** Existing production entry point; session thresholds and callers remain unchanged. */
    fun show(context: Context, stage: String, minutes: Int): Boolean {
        if (!AlertPreferences.enabled(context, stage) || !canPostNotifications(context, stage)) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        ensureChannel(manager, stage)

        val intervention = stage.toInterventionStage()
        val openIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply {
                if (intervention != null && intervention != InterventionStage.GENTLE_REMINDER) {
                    putExtra(EXTRA_INTERVENTION_STAGE, intervention.id)
                }
                if (stage == AlertPreferences.BREAK_PROMPT) {
                    // Retained for compatibility with notifications already produced by this app.
                    putExtra(EXTRA_SHOW_BREAK_INTERVENTION, true)
                }
            }
        val pendingOpen = PendingIntent.getActivity(
            context,
            minutes,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val message = when (stage) {
            AlertPreferences.GENTLE_REMINDER -> "You've been scrolling for 15 minutes. Take a moment to rest your eyes or pause."
            AlertPreferences.FOCUS_ALARM -> "Your detected session has reached $minutes minutes. Take a moment away from the feed."
            else -> "Your detected session has reached $minutes minutes. Start a short break when you're ready."
        }
        val notificationId = SESSION_NOTIFICATION_BASE + minutes
        manager.notify(
            notificationId,
            NotificationCompat.Builder(context, notificationChannelId(stage))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(
                    if (stage == AlertPreferences.GENTLE_REMINDER) "Unscroll · 15m"
                    else "Unscroll session reminder"
                )
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingOpen)
                .setDeleteIntent(dismissIntent(context, notificationId))
                .addAction(0, "Dismiss", dismissIntent(context, notificationId))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
        )
        return true
    }

    /** Posts an immediate test notification that opens the selected intervention preview. */
    fun showTestIntervention(context: Context, stage: InterventionStage): Boolean {
        if (!canPostNotifications(context, stage.preferenceKey())) return false
        return runCatching {
            postTestNotification(context, stage)
            true
        }.getOrDefault(false)
    }

    fun showTestGentleReminder(context: Context): Boolean =
        showTestIntervention(context, InterventionStage.GENTLE_REMINDER)

    /** Schedule an inexact, user-requested five-minute snooze without exact-alarm access. */
    fun scheduleSnooze(
        context: Context,
        stage: InterventionStage,
        testPreview: Boolean,
        delayMillis: Long = SNOOZE_DELAY_MILLIS
    ): Boolean {
        if (!canPostNotifications(context, stage.preferenceKey())) return false
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlertNotificationReceiver::class.java)
            .setAction(AlertNotificationReceiver.ACTION_SHOW_INTERVENTION)
            .putExtra(EXTRA_INTERVENTION_STAGE, stage.id)
            .putExtra(EXTRA_TEST_PREVIEW, testPreview)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_SNOOZE_BASE + stage.ordinal + if (testPreview) 0 else 100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return runCatching {
            alarm.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + delayMillis.coerceAtLeast(1_000L),
                pending
            )
            true
        }.getOrDefault(false)
    }

    fun showSnoozed(context: Context, stageId: String?, testPreview: Boolean): Boolean {
        val stage = InterventionStage.fromId(stageId) ?: return false
        val key = stage.preferenceKey()
        if (!canPostNotifications(context, key)) return false
        if (!testPreview) {
            return show(context, key, stage.minutes)
        }
        return runCatching {
            postTestNotification(context, stage)
            true
        }.getOrDefault(false)
    }

    private fun postTestNotification(context: Context, stage: InterventionStage) {
        val manager = context.getSystemService(NotificationManager::class.java)
        ensureChannel(manager, stage.preferenceKey())
        val notificationId = TEST_NOTIFICATION_BASE + stage.ordinal
        val openIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_INTERVENTION_STAGE, stage.id)
            .putExtra(EXTRA_TEST_PREVIEW, true)
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val (title, body) = if (stage == InterventionStage.GENTLE_REMINDER) {
            "Unscroll · 15m · TEST" to
                "You've been scrolling for 15 minutes. Take a moment to rest your eyes or pause."
        } else {
            "Unscroll · ${stage.minutes}m · TEST" to
                "Your ${stage.title()} preview is ready. Tap to open the test experience."
        }
        manager.notify(
            notificationId,
            NotificationCompat.Builder(context, notificationChannelId(stage.preferenceKey()))
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(contentPending)
                .setDeleteIntent(dismissIntent(context, notificationId))
                .addAction(0, "Dismiss", dismissIntent(context, notificationId))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
        )
    }

    private fun ensureChannel(manager: NotificationManager, stageKey: String) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val isFrictionAlarm = stageKey == AlertPreferences.FOCUS_ALARM
        val isFullBreak = stageKey == AlertPreferences.BREAK_PROMPT
        manager.createNotificationChannel(
            NotificationChannel(
                notificationChannelId(stageKey),
                when {
                    isFrictionAlarm -> "Friction alarm"
                    isFullBreak -> "Full break prompts"
                    else -> "Session reminders"
                },
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = when {
                    isFrictionAlarm -> "Sound and vibration alerts for sustained app sessions"
                    isFullBreak -> "Break prompts for sustained app sessions"
                    else -> "Gentle reminders based on detected app sessions"
                }
                if (isFrictionAlarm || isFullBreak) {
                    enableVibration(true)
                    setVibrationPattern(longArrayOf(0, 220, 120, 220))
                }
            }
        )
    }

    private fun notificationChannelId(stageKey: String?): String = when (stageKey) {
        AlertPreferences.FOCUS_ALARM -> FRICTION_CHANNEL_ID
        AlertPreferences.BREAK_PROMPT -> BREAK_CHANNEL_ID
        else -> CHANNEL_ID
    }

    private fun dismissIntent(context: Context, notificationId: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            900 + notificationId,
            Intent(context, AlertNotificationReceiver::class.java)
                .setAction(AlertNotificationReceiver.ACTION_DISMISS_INTERVENTION)
                .putExtra(AlertNotificationReceiver.EXTRA_NOTIFICATION_ID, notificationId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun String.toInterventionStage(): InterventionStage? = when (this) {
        AlertPreferences.GENTLE_REMINDER -> InterventionStage.GENTLE_REMINDER
        AlertPreferences.FOCUS_ALARM -> InterventionStage.FRICTION_ALARM
        AlertPreferences.BREAK_PROMPT -> InterventionStage.FULL_BREAK
        else -> null
    }

    private fun InterventionStage.preferenceKey(): String = when (this) {
        InterventionStage.GENTLE_REMINDER -> AlertPreferences.GENTLE_REMINDER
        InterventionStage.FRICTION_ALARM -> AlertPreferences.FOCUS_ALARM
        InterventionStage.FULL_BREAK -> AlertPreferences.BREAK_PROMPT
    }

    private fun InterventionStage.title(): String = when (this) {
        InterventionStage.GENTLE_REMINDER -> "Gentle Reminder"
        InterventionStage.FRICTION_ALARM -> "Friction Alarm"
        InterventionStage.FULL_BREAK -> "Full Break"
    }

    const val EXTRA_SHOW_BREAK_INTERVENTION = InterventionIntent.EXTRA_SHOW_BREAK_INTERVENTION
    const val EXTRA_INTERVENTION_STAGE = InterventionIntent.EXTRA_INTERVENTION_STAGE
    const val EXTRA_TEST_PREVIEW = InterventionIntent.EXTRA_TEST_PREVIEW
    const val SESSION_NOTIFICATION_BASE = 600
    const val SNOOZE_DELAY_MILLIS = 5 * 60_000L
}
