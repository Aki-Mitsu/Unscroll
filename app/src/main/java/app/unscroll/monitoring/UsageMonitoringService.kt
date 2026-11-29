package app.unscroll.monitoring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import androidx.core.app.NotificationCompat
import app.unscroll.R
import app.unscroll.alerts.BudgetAlertNotifier
import app.unscroll.alerts.SessionAlertNotifier
import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.data.local.preferences.BudgetPreferences
import app.unscroll.data.local.preferences.MonitoringPreferences
import app.unscroll.data.local.preferences.SettingsPreferences
import app.unscroll.data.network.NetworkUsageRepository
import app.unscroll.data.network.ForegroundAppRepository
import app.unscroll.domain.detection.SessionDetector

class UsageMonitoringService : Service() {
    private var worker: HandlerThread? = null
    private var handler: Handler? = null
    private val sampleRunnable = Runnable { sampleAndSchedule() }

    override fun onCreate() {
        super.onCreate()
        worker = HandlerThread("unscroll-network-stats").also { it.start() }
        handler = Handler(worker!!.looper)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopMonitoring()
            return START_NOT_STICKY
        }
        try {
            val notification = foregroundNotification()
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            MonitoringPreferences.setRunning(this, true)
            handler?.removeCallbacks(sampleRunnable)
            handler?.post(sampleRunnable)
        } catch (_: Exception) {
            MonitoringPreferences.setRunning(this, false)
            MonitoringPreferences.setStatus(
                this,
                "Monitoring couldn't start. Check Usage Access, notifications, and this phone's background settings."
            )
            sendBroadcast(Intent(ACTION_SAMPLE_UPDATED).setPackage(packageName))
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun sampleAndSchedule() {
        val now = System.currentTimeMillis()
        val config = SettingsPreferences.load(this)

        try {
            val foregroundSample = ForegroundAppRepository.sample(this, now)
            if (foregroundSample == null) {
                MonitoringPreferences.setStatus(
                    this,
                    "Usage Access readings are unavailable. Check Usage Access in Settings."
                )
            } else {
                val enabledStages = AlertPreferences.stages()
                    .filter { AlertPreferences.enabled(this, it) }
                    .toSet()
                val previousState = SessionDetector.loadState(this)
                val update = SessionDetector.evaluate(
                    previous = previousState,
                    trackedAppInForeground = foregroundSample.trackedAppInForeground,
                    now = now,
                    config = config,
                    foregroundSinceMillis = foregroundSample.foregroundSinceMillis,
                    enabledStages = enabledStages
                )
                SessionDetector.saveState(this, update.state)
                MonitoringPreferences.updateSession(
                    this,
                    update.sessionMinutes,
                    update.active,
                    now
                )
                val remindersCanPost = SessionAlertNotifier.canPostNotifications(this)
                MonitoringPreferences.setStatus(
                    this,
                    when {
                        enabledStages.isNotEmpty() && !remindersCanPost ->
                            "Session timing is active, but notifications are blocked. Check notification permission and channel settings."
                        update.active -> "Tracking a monitored app foreground session."
                        else -> "No monitored app is currently in the foreground."
                    }
                )
                update.triggeredStages.forEach { stage ->
                    val minutes = when (stage) {
                        AlertPreferences.GENTLE_REMINDER -> 15
                        AlertPreferences.FOCUS_ALARM -> 25
                        else -> 35
                    }
                    runCatching {
                        SessionAlertNotifier.show(this, stage, minutes)
                    }.onSuccess { posted ->
                        if (!posted) {
                            MonitoringPreferences.setStatus(
                                this,
                                "A reminder could not be posted. Check notification permission and channel settings."
                            )
                        }
                    }.onFailure {
                        MonitoringPreferences.setStatus(
                            this,
                            "A reminder could not be posted. Check notification permission and channel settings."
                        )
                    }
                }
            }

            val networkSnapshot = runCatching {
                NetworkUsageRepository.queryToday(this)
            }.getOrNull()
            val budgetConfig = runCatching { BudgetPreferences.load(this) }.getOrNull()
            if (networkSnapshot != null && budgetConfig != null) {
                runCatching {
                    BudgetAlertNotifier.evaluate(this, networkSnapshot, budgetConfig)
                }
            }
            if (networkSnapshot?.totalBytes != null) {
                MonitoringPreferences.updateSample(
                    this,
                    MonitoringPreferences.sessionMinutes(this),
                    MonitoringPreferences.isActive(this),
                    now,
                    networkSnapshot.totalBytes!!,
                    networkSnapshot.mobileBytes ?: 0L,
                    networkSnapshot.wifiBytes ?: 0L
                )
            }
        } catch (_: Exception) {
            MonitoringPreferences.setStatus(
                this,
                "A monitoring reading failed. The service will retry."
            )
        } finally {
            sendBroadcast(Intent(ACTION_SAMPLE_UPDATED).setPackage(packageName))
            handler?.postDelayed(sampleRunnable, config.samplingIntervalSeconds * 1_000L)
        }
    }

    private fun stopMonitoring() {
        handler?.removeCallbacks(sampleRunnable)
        MonitoringPreferences.setRunning(this, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Usage monitoring", NotificationManager.IMPORTANCE_LOW)
                    .apply { description = "Shown while Unscroll monitors app network usage" }
            )
        }
    }

    private fun foregroundNotification(): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Unscroll monitoring")
            .setContentText("Checking app network usage on this device")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

    override fun onDestroy() {
        handler?.removeCallbacksAndMessages(null)
        worker?.quitSafely()
        MonitoringPreferences.setRunning(this, false)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "app.unscroll.monitoring.START"
        const val ACTION_STOP = "app.unscroll.monitoring.STOP"
        const val ACTION_SAMPLE_UPDATED = "app.unscroll.monitoring.SAMPLE_UPDATED"
        private const val CHANNEL_ID = "unscroll_monitoring"
        private const val NOTIFICATION_ID = 701
    }
}