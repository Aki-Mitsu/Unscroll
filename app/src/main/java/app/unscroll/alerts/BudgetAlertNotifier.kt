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

/**
 * Posts once-per-day cellular and combined Wi-Fi budget alerts, independently of session alerts.
 */
internal object BudgetAlertNotifier {
    private const val CHANNEL_ID = "unscroll_budget_alerts"
    private const val PREFERENCES_FILE = "budget_alert_state"
    private const val DAY_KEY = "local_day"
    private const val WIFI_FLAGS = "wifi_thresholds"
    private const val WIFI_APPROACHING_ID = 8_010
    private const val WIFI_REACHED_ID = 8_011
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
                .putInt(WIFI_FLAGS, 0)
                .commit()
            if (!reset) return
        }

        targets.forEach { target ->
            if (!MonitoredAppsPreferences.isEnabled(context, target.key)) return@forEach
            val reading = snapshot.apps.firstOrNull { it.name == target.name } ?: return@forEach
            if (!reading.installed) return@forEach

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

        evaluateWifiBudget(context, manager, snapshot, config, preferences)
    }

    private fun evaluateWifiBudget(
        context: Context,
        manager: NotificationManager,
        snapshot: UsageSnapshot,
        config: BudgetConfig,
        preferences: android.content.SharedPreferences
    ) {
        val monitoredApps = MonitoredAppsPreferences.enabledKeys(context)
        if (monitoredApps.isEmpty()) return
        val wifiUsageBytes = snapshot.wifiBytesFor(monitoredApps)?.takeIf { it >= 0L } ?: return
        val budgetBytes = config.wifiDailyCapMb.toLong() * BYTES_PER_MEGABYTE
        if (budgetBytes <= 0L) return

        val usageRatio = wifiUsageBytes.toDouble() / budgetBytes.toDouble()
        val flags = preferences.getInt(WIFI_FLAGS, 0)
        if (usageRatio >= 1.0 && (flags and REACHED_FLAG) == 0) {
            if (postWifiThreshold(context, manager, reached = true)) {
                preferences.edit()
                    .putInt(WIFI_FLAGS, flags or APPROACHING_FLAG or REACHED_FLAG)
                    .commit()
            }
        } else if (
            usageRatio >= APPROACHING_RATIO &&
            (flags and APPROACHING_FLAG) == 0 &&
            (flags and REACHED_FLAG) == 0
        ) {
            if (postWifiThreshold(context, manager, reached = false)) {
                preferences.edit()
                    .putInt(WIFI_FLAGS, flags or APPROACHING_FLAG)
                    .commit()
            }
        }
    }

    private fun postWifiThreshold(
        context: Context,
        manager: NotificationManager,
        reached: Boolean
    ): Boolean {
        if (!canPostNotifications(context, manager)) return false
        val notificationId = if (reached) WIFI_REACHED_ID else WIFI_APPROACHING_ID
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title = if (reached) "Wi-Fi data budget reached" else "Approaching Wi-Fi data budget"
        val message = if (reached) {
            "Combined Wi-Fi usage for selected apps has reached its daily limit."
        } else {
            "Combined Wi-Fi usage for selected apps is approaching its daily limit."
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

    private fun postThreshold(
        context: Context,
        manager: NotificationManager,
        target: Target,
        reached: Boolean
    ): Boolean {
        if (!canPostNotifications(context, manager)) return false

        val notificationId = notificationId(target, reached)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val title: String
        val message: String
        if (reached) {
            title = "Mobile data budget reached"
            message = "You've reached your ${target.name} mobile data budget."
        } else {
            title = "Approaching mobile data budget"
            message = "${target.name} is approaching its daily mobile data budget."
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
                    description = "Notifies when monitored app cellular or combined Wi-Fi usage approaches or reaches its daily budget"
                }
            )
        }
    }

    private fun notificationId(target: Target, reached: Boolean): Int =
        NOTIFICATION_ID_BASE + target.index * 2 + (if (reached) 1 else 0)

    private fun flagsKey(appKey: String): String = "thresholds_${appKey}"

    private fun localDayKey(timeMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(timeMillis))

    private const val APPROACHING_RATIO = 0.8
    private const val BYTES_PER_MEGABYTE = 1024L * 1024L
}
