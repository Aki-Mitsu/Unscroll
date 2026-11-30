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
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.unscroll.MainActivity
import app.unscroll.R
import app.unscroll.ui.alerts.InterventionIntent
import app.unscroll.ui.alerts.InterventionStage

internal object GuidedDemoNotifications {
    private const val CHANNEL_ID = "unscroll_guided_demo"
    private const val NOTIFICATION_BASE = 760
    private const val SNOOZE_REQUEST_BASE = 860

    fun post(context: Context, runId: Long, stage: InterventionStage): String? = runCatching {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Guided demo", NotificationManager.IMPORTANCE_DEFAULT)
                    .apply { description = "Notifications used only by the 45-second Guided Demo Session." }
            )
            if (manager.getNotificationChannel(CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
                return "Guided Demo notifications are disabled. Enable the Guided demo channel in Android Settings."
            }
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return "Notification permission is off. Enable it to receive the Guided Demo stages."
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return "Unscroll notifications are disabled in Android Settings."
        }

        val message = when (stage) {
            InterventionStage.GENTLE_REMINDER ->
                "DEMO · Gentle Reminder (simulated 15-minute session). Tap to open Home."
            InterventionStage.FRICTION_ALARM ->
                "DEMO · Friction Alarm (simulated 25-minute session). Tap to open the intervention."
            InterventionStage.FULL_BREAK ->
                "DEMO · Full Break (simulated 35-minute session). Tap to open the intervention."
        }
        val notificationId = NOTIFICATION_BASE + stage.ordinal
        val openIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE, stage.id)
            .putExtra(InterventionIntent.EXTRA_GUIDED_DEMO, true)
            .putExtra(InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID, runId)
        val contentIntent = PendingIntent.getActivity(
            context, notificationId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(
            notificationId,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Unscroll · Guided Demo")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
        )
        null
    }.getOrElse { "Guided Demo notification could not be posted: " + (it.message ?: "delivery failed") }

    fun scheduleSnooze(context: Context, runId: Long, stage: InterventionStage): Boolean {
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return false
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            manager.getNotificationChannel(CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE
        ) return false

        return runCatching {
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, AlertNotificationReceiver::class.java)
                .setAction(AlertNotificationReceiver.ACTION_SHOW_GUIDED_DEMO_SNOOZE)
                .putExtra(InterventionIntent.EXTRA_INTERVENTION_STAGE, stage.id)
                .putExtra(InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID, runId)
            val pending = PendingIntent.getBroadcast(
                context,
                SNOOZE_REQUEST_BASE + stage.ordinal,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarm.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + SessionAlertNotifier.SNOOZE_DELAY_MILLIS,
                pending
            )
            true
        }.getOrDefault(false)
    }

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        repeat(InterventionStage.entries.size) { index ->
            manager.cancel(NOTIFICATION_BASE + index)
            val intent = Intent(context, AlertNotificationReceiver::class.java)
                .setAction(AlertNotificationReceiver.ACTION_SHOW_GUIDED_DEMO_SNOOZE)
            val pending = PendingIntent.getBroadcast(
                context,
                SNOOZE_REQUEST_BASE + index,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pending)
            pending.cancel()
        }
    }
}
