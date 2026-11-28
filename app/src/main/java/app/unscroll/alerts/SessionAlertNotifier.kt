package app.unscroll.alerts

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import app.unscroll.MainActivity
import app.unscroll.R
import app.unscroll.data.local.preferences.AlertPreferences

internal object SessionAlertNotifier {
    private const val CHANNEL_ID = "unscroll_session_alerts"

    fun canPostNotifications(context: Context): Boolean {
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = manager.getNotificationChannel(CHANNEL_ID)
            if (channel != null && channel.importance == NotificationManager.IMPORTANCE_NONE) {
                return false
            }
        }
        return true
    }

    fun show(context: Context, stage: String, minutes: Int): Boolean {
        if (!AlertPreferences.enabled(context, stage) || !canPostNotifications(context)) return false
        val manager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Session reminders", NotificationManager.IMPORTANCE_HIGH)
                    .apply { description = "Reminders based on detected foreground app sessions" }
            )
        }
        val openAppIntent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .apply {
                if (stage == AlertPreferences.BREAK_PROMPT) {
                    putExtra(EXTRA_SHOW_BREAK_INTERVENTION, true)
                }
            }
        val pendingIntent = PendingIntent.getActivity(
            context,
            minutes,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val message = when (stage) {
            AlertPreferences.GENTLE_REMINDER -> "You've had a long social app session. Consider checking in with yourself."
            AlertPreferences.FOCUS_ALARM -> "Your detected session has reached $minutes minutes. Take a moment away from the feed."
            else -> "Your detected session has reached $minutes minutes. Start a short break when you're ready."
        }
        manager.notify(
            SESSION_NOTIFICATION_BASE + minutes,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Unscroll session reminder")
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build()
        )
        return true
    }

    const val EXTRA_SHOW_BREAK_INTERVENTION = "app.unscroll.extra.SHOW_BREAK_INTERVENTION"
    const val SESSION_NOTIFICATION_BASE = 600
}
