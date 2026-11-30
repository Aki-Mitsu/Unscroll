package app.unscroll.alerts

import android.Manifest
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
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.data.local.preferences.MonitoredAppsPreferences
import app.unscroll.domain.budgets.BudgetConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Posts daily cellular and Wi-Fi budget threshold alerts. */
internal object BudgetAlertNotifier {
    private const val CHANNEL_ID = "unscroll_budget_alerts"
    private const val PREFERENCES_FILE = "budget_alert_state"
    private const val DAY_KEY = "local_day"
    private const val WIFI_APP_NOTIFICATION_ID_BASE = 8_020
    private const val APPROACHING_FLAG = 1
    private const val REACHED_FLAG = 2
    private const val NOTIFICATION_ID_BASE = 8_000
    private data class Target(
        val name: String,
        val key: String,
        val index: Int
    )

    private val targets = listOf(
        Target("TikTok", BudgetConfig.TIKTOK, 0),
        Target("Instagram", BudgetConfig.INSTAGRAM, 1),
        Target("Facebook", BudgetConfig.FACEBOOK, 2)
    )

    fun evaluate(context: Context, snapshot: UsageSnapshot, config: BudgetConfig) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        ensureChannel(manager)

        val today = localDayKey()
        if (snapshot.sampledAtMillis <= 0L || localDayKey(snapshot.sampledAtMillis) != today) return

        val preferences = context.applicationContext
            .getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)
        if (preferences.getString(DAY_KEY, null) != today) {
            val reset = preferences.edit()
                .putString(DAY_KEY, today)
                .putInt(flagsKey(BudgetConfig.TIKTOK), 0)
                .putInt(flagsKey(BudgetConfig.INSTAGRAM), 0)
                .putInt(flagsKey(BudgetConfig.FACEBOOK), 0)
                .putInt(wifiFlagsKey(BudgetConfig.TIKTOK), 0)
                .putInt(wifiFlagsKey(BudgetConfig.INSTAGRAM), 0)
                .putInt(wifiFlagsKey(BudgetConfig.FACEBOOK), 0)
                .commit()
            if (!reset) return
        }

        targets.forEach { target ->
            if (!MonitoredAppsPreferences.isEnabled(context, target.key)) return@forEach
            val reading = snapshot.apps.firstOrNull { it.name == target.name } ?: return@forEach
            if (!reading.installed) return@forEach

            val wifiUsageBytes = reading.wifiBytes?.takeIf { it >= 0L }
            val wifiBudgetMb = config.wifiCapFor(target.key)
            if (wifiUsageBytes != null && wifiBudgetMb > 0) {
                val wifiRatio = wifiUsageBytes.toDouble() /
                    (wifiBudgetMb.toLong() * BYTES_PER_MEGABYTE).toDouble()
                val wifiStateKey = wifiFlagsKey(target.key)
                val wifiFlags = preferences.getInt(wifiStateKey, 0)
                if (wifiRatio >= 1.0 && (wifiFlags and REACHED_FLAG) == 0) {
                    if (postThreshold(context, manager, target, reached = true, wifi = true)) {
                        preferences.edit().putInt(
                            wifiStateKey,
                            wifiFlags or APPROACHING_FLAG or REACHED_FLAG
                        ).commit()
                    }
                } else if (
                    wifiRatio >= APPROACHING_RATIO &&
                    (wifiFlags and APPROACHING_FLAG) == 0 &&
                    (wifiFlags and REACHED_FLAG) == 0 &&
                    postThreshold(context, manager, target, reached = false, wifi = true)
                ) {
                    preferences.edit().putInt(wifiStateKey, wifiFlags or APPROACHING_FLAG).commit()
                }
            }

            val mobileUsageBytes = reading.mobileBytes
                ?.takeIf { it >= 0L } ?: return@forEach
            val budgetMb = config.mobileCapFor(target.key)
            if (budgetMb <= 0) return@forEach

            val budgetBytes = budgetMb.toLong() * BYTES_PER_MEGABYTE
            val usageRatio = mobileUsageBytes.toDouble() / budgetBytes.toDouble()
            val stateKey = flagsKey(target.key)
            val flags = preferences.getInt(stateKey, 0)

            if (usageRatio >= 1.0 && (flags and REACHED_FLAG) == 0) {
                if (postThreshold(context, manager, target, reached = true)) {
                    preferences.edit()
                        .putInt(stateKey, flags or APPROACHING_FLAG or REACHED_FLAG)
                        .commit()
                }
            } else if (
                usageRatio >= APPROACHING_RATIO &&
                (flags and APPROACHING_FLAG) == 0 &&
                (flags and REACHED_FLAG) == 0
            ) {
                if (postThreshold(context, manager, target, reached = false)) {
                    preferences.edit()
                        .putInt(stateKey, flags or APPROACHING_FLAG)
                        .commit()
                }
            }
        }

    }

    private fun postThreshold(
        context: Context,
        manager: NotificationManager,
        target: Target,
        reached: Boolean,
        wifi: Boolean = false
    ): Boolean {
        if (!canPostNotifications(context, manager)) return false

        val notificationId = notificationId(target, reached, wifi)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title: String
        val message: String
        if (wifi && reached) {
            title = "Wi-Fi budget reached"
            message = "You've reached ${target.name}'s daily Wi-Fi data budget."
        } else if (wifi) {
            title = "Approaching Wi-Fi budget"
            message = "${target.name} is approaching its daily Wi-Fi data budget."
        } else if (reached) {
            title = "Cellular data budget reached"
            message = "You've reached your ${target.name} cellular data budget."
        } else {
            title = "Approaching cellular data budget"
            message = "${target.name} is approaching its daily cellular data budget."
        }

        return runCatching {
            manager.notify(
                notificationId,
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(title)
                    .setContentText(message)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setOnlyAlertOnce(true)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build()
            )
            true
        }.getOrDefault(false)
    }

    private fun canPostNotifications(context: Context, manager: NotificationManager): Boolean {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return false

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

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Data budget alerts",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Notifies when a monitored app's cellular or Wi-Fi usage approaches or reaches its daily budget"
                }
            )
        }
    }

    private fun notificationId(target: Target, reached: Boolean, wifi: Boolean = false): Int =
        (if (wifi) WIFI_APP_NOTIFICATION_ID_BASE else NOTIFICATION_ID_BASE) +
            target.index * 2 + (if (reached) 1 else 0)

    private fun flagsKey(appKey: String): String = "thresholds_${appKey}"
    private fun wifiFlagsKey(appKey: String): String = "wifi_thresholds_${appKey}"

    private fun localDayKey(timeMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMillis))

    private const val APPROACHING_RATIO = 0.8
    private const val BYTES_PER_MEGABYTE = 1024L * 1024L
}
