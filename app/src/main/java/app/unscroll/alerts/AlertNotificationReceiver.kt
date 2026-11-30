package app.unscroll.alerts

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import app.unscroll.MainActivity
import app.unscroll.R
import app.unscroll.data.local.preferences.AlertPreferences

class AlertNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_SNOOZE -> {
                context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
                schedule(context, SNOOZE_MINUTES * 60_000L)
            }
            ACTION_DISMISS -> {
                context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
                AlertPreferences.clearTestReminder(context)
            }
            ACTION_SHOW_GUIDED_DEMO_SNOOZE -> {
                val runId = intent.getLongExtra(
                    app.unscroll.ui.alerts.InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID, 0L
                )
                val stage = app.unscroll.ui.alerts.InterventionStage.fromId(
                    intent.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE)
                )
                if (stage != null && GuidedDemoSession.matchesRun(context, runId)) {
                    GuidedDemoNotifications.post(context, runId, stage)
                }
            }
            ACTION_SHOW_INTERVENTION -> SessionAlertNotifier.showSnoozed(
                context,
                intent.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE),
                intent.getBooleanExtra(SessionAlertNotifier.EXTRA_TEST_PREVIEW, false)
            )
            ACTION_DISMISS_INTERVENTION -> context
                .getSystemService(NotificationManager::class.java)
                .cancel(intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1))
            else -> showNotification(context)
        }
    }

    companion object {
        const val ACTION_SHOW = "app.unscroll.alerts.SHOW_TEST_REMINDER"
        const val ACTION_SNOOZE = "app.unscroll.alerts.SNOOZE_TEST_REMINDER"
        const val ACTION_DISMISS = "app.unscroll.alerts.DISMISS_TEST_REMINDER"
        const val ACTION_SHOW_INTERVENTION = "app.unscroll.alerts.SHOW_INTERVENTION"
        const val ACTION_SHOW_GUIDED_DEMO_SNOOZE = "app.unscroll.alerts.SHOW_GUIDED_DEMO_SNOOZE"
        const val ACTION_DISMISS_INTERVENTION = "app.unscroll.alerts.DISMISS_INTERVENTION"
        const val EXTRA_NOTIFICATION_ID = "app.unscroll.alerts.NOTIFICATION_ID"
        private const val CHANNEL_ID = "unscroll_reminders"
        private const val NOTIFICATION_ID = 501
        private const val REQUEST_SHOW = 501
        private const val SNOOZE_MINUTES = 5

        fun schedule(context: Context, delayMillis: Long) {
            val at = System.currentTimeMillis() + delayMillis
            AlertPreferences.setTestReminderAt(context, at)
            val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            manager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                at,
                pendingIntent(context)
            )
        }

        fun cancel(context: Context) {
            val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            manager.cancel(pendingIntent(context))
            AlertPreferences.clearTestReminder(context)
            context.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
        }

        private fun pendingIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                REQUEST_SHOW,
                Intent(context, AlertNotificationReceiver::class.java).setAction(ACTION_SHOW),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        private fun actionIntent(context: Context, action: String, requestCode: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                requestCode,
                Intent(context, AlertNotificationReceiver::class.java).setAction(action),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        private fun showNotification(context: Context) {
            AlertPreferences.clearTestReminder(context)
            val manager = context.getSystemService(NotificationManager::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Unscroll reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply { description = "Break reminders scheduled from Unscroll" }
                )
            }
            val openApp = PendingIntent.getActivity(
                context,
                REQUEST_SHOW,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Unscroll reminder")
                .setContentText("This is your scheduled test reminder.")
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .addAction(
                    0,
                    "Snooze 5 min",
                    actionIntent(context, ACTION_SNOOZE, REQUEST_SHOW + 1)
                )
                .addAction(
                    0,
                    "Dismiss",
                    actionIntent(context, ACTION_DISMISS, REQUEST_SHOW + 2)
                )
                .build()
            manager.notify(NOTIFICATION_ID, notification)
        }
    }
}