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
import android.os.SystemClock
import android.util.Log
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
import app.unscroll.domain.detection.NetworkActivityClassification
import app.unscroll.domain.detection.NetworkActivityCounters
import app.unscroll.domain.detection.NetworkActivityLogic
import app.unscroll.domain.detection.NetworkActivitySnapshot
import app.unscroll.domain.detection.DetectionConfig
import app.unscroll.domain.detection.SessionDetector

class UsageMonitoringService : Service() {
    private var worker: HandlerThread? = null
    private var handler: Handler? = null
    private var sampleCycleId = 0L
    private var lastKnownSamplingIntervalSeconds = DetectionConfig.DEFAULT_SAMPLING_INTERVAL_SECONDS
    private val sampleRunnable = Runnable { runSampleCycle() }

    override fun onCreate() {
        super.onCreate()
        worker = HandlerThread("unscroll-network-stats").also { it.start() }
        handler = Handler(worker!!.looper)
        SessionDetector.prepareForServiceStart(this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(
            SessionDiagnostics.TAG,
            "service onStartCommand startId=$startId action=${intent?.action ?: "none"}"
        )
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
            MonitoringPreferences.setStatus(this, "Monitoring is active. Checking app network usage…")
            notifyMonitoringStateChanged()
            handler?.removeCallbacks(sampleRunnable)
            val initialPostAccepted = handler?.post(sampleRunnable) ?: false
            logSchedulerState("initial post", cycleId = 0L, delayMillis = 0L, accepted = initialPostAccepted)
        } catch (_: Exception) {
            MonitoringPreferences.setRunning(this, false)
            MonitoringPreferences.setStatus(
                this,
                "Monitoring couldn't start. Check Usage Access, notifications, and this phone's background settings."
            )
            sendBroadcast(Intent(ACTION_SAMPLE_UPDATED).setPackage(packageName))
            notifyMonitoringStateChanged()
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun runSampleCycle() {
        val cycleId = ++sampleCycleId
        val cycleStartedAt = SystemClock.elapsedRealtime()
        var nextDelayMillis = resolveSamplingDelayMillis(
            configuredIntervalSeconds = null,
            fallbackIntervalSeconds = lastKnownSamplingIntervalSeconds
        )
        Log.d(
            SessionDiagnostics.TAG,
            "sampleRunnable ENTER cycleId=$cycleId elapsedRealtimeMs=$cycleStartedAt " +
                "threadAlive=${worker?.isAlive == true} " +
                "looperThreadAlive=${handler?.looper?.thread?.isAlive == true}"
        )
        try {
            nextDelayMillis = sampleAndSchedule(cycleId)
            Log.d(
                SessionDiagnostics.TAG,
                "sampleAndSchedule RETURN cycleId=$cycleId " +
                    "elapsedRealtimeMs=${SystemClock.elapsedRealtime()} " +
                    "durationMs=${SystemClock.elapsedRealtime() - cycleStartedAt}"
            )
        } catch (error: Exception) {
            Log.e(
                SessionDiagnostics.TAG,
                "Sampling cycle failed; retrying in ${nextDelayMillis}ms " +
                    "cycleId=$cycleId elapsedRealtimeMs=${SystemClock.elapsedRealtime()}",
                error
            )
            runCatching {
                MonitoringPreferences.setStatus(this, "A monitoring reading failed. The service will retry.")
            }
        } finally {
            val accepted = handler?.postDelayed(sampleRunnable, nextDelayMillis) ?: false
            logSchedulerState("next post", cycleId, nextDelayMillis, accepted)
            runCatching { sendBroadcast(Intent(ACTION_SAMPLE_UPDATED).setPackage(packageName)) }
            Log.d(
                SessionDiagnostics.TAG,
                "sampleRunnable EXIT cycleId=$cycleId " +
                    "elapsedRealtimeMs=${SystemClock.elapsedRealtime()}"
            )
        }
    }

    private fun sampleAndSchedule(cycleId: Long): Long {
        Log.d(
            SessionDiagnostics.TAG,
            "sampleAndSchedule START cycleId=$cycleId " +
                "elapsedRealtimeMs=${SystemClock.elapsedRealtime()}"
        )
        Log.d(
            SessionDiagnostics.TAG,
            "cycleId=$cycleId SettingsPreferences.load START " +
                "elapsedRealtimeMs=${SystemClock.elapsedRealtime()}"
        )
        val configResult = runCatching { SettingsPreferences.load(this) }
        Log.d(
            SessionDiagnostics.TAG,
            "cycleId=$cycleId SettingsPreferences.load RETURN success=${configResult.isSuccess}"
        )
        configResult.exceptionOrNull()?.let { error ->
            Log.e(SessionDiagnostics.TAG, "cycleId=$cycleId SettingsPreferences.load FAILED", error)
        }
        val config = configResult.getOrThrow()
        val intervalMillis = resolveSamplingDelayMillis(
            configuredIntervalSeconds = config.samplingIntervalSeconds,
            fallbackIntervalSeconds = lastKnownSamplingIntervalSeconds
        )
        lastKnownSamplingIntervalSeconds = (intervalMillis / 1_000L).toInt()
        Log.d(
            SessionDiagnostics.TAG,
            "cycleId=$cycleId samplingIntervalSeconds=${config.samplingIntervalSeconds} " +
                "idleGapMinutes=${config.idleGapMinutes}"
        )

        try {
            // This single daily snapshot feeds both session detection and budget alerts.
            Log.d(SessionDiagnostics.TAG, "before NetworkUsageRepository.queryToday")
            val networkResult = runCatching {
                NetworkUsageRepository.queryToday(this)
            }
            Log.d(
                SessionDiagnostics.TAG,
                "after NetworkUsageRepository.queryToday success=${networkResult.isSuccess}"
            )
            networkResult.exceptionOrNull()?.let { error ->
                Log.e(SessionDiagnostics.TAG, "NetworkUsageRepository.queryToday failed", error)
            }
            val networkSnapshot = networkResult.getOrNull()
            SessionDiagnostics.logNetworkSnapshot(
                this,
                networkSnapshot,
                networkResult.exceptionOrNull()
            )
            val now = System.currentTimeMillis()
            val elapsedNow = SystemClock.elapsedRealtime()
            val foregroundSample = ForegroundAppRepository.sample(this, now)
            if (!foregroundSample.available) {
                Log.w(
                    SessionDiagnostics.TAG,
                    "cycleId=$cycleId foreground result unavailable " +
                        "reason=${foregroundSample.unavailableReason ?: "unknown"}"
                )
            }
            val foregroundPackage = foregroundSample.packageName
                .takeIf { foregroundSample.trackedAppInForeground }
            SessionDiagnostics.logForeground(this, foregroundSample, now)
            val activitySnapshot = networkSnapshot?.let { snapshot ->
                NetworkActivitySnapshot(
                    wallTimeMillis = snapshot.sampledAtMillis,
                    elapsedRealtimeMillis = snapshot.sampledAtElapsedRealtimeMillis,
                    localDayStartMillis = snapshot.localDayStartMillis,
                    apps = snapshot.apps.mapNotNull { app ->
                        val identity = app.uidIdentity
                        if (!app.installed || app.key.isBlank() || identity.isNullOrBlank()) {
                            null
                        } else {
                            NetworkActivityCounters(
                                key = app.key,
                                identity = identity,
                                packageNames = app.packageNames,
                                mobileBytes = app.mobileBytes,
                                wifiBytes = app.wifiBytes
                            )
                        }
                    }
                )
            }
            val enabledStages = AlertPreferences.stages()
                .filter { AlertPreferences.enabled(this, it) }
                .toSet()
            val previousSessionState = SessionDetector.loadState(this)
            SessionDiagnostics.log(
                this,
                "confirmation before pending=${previousSessionState.pendingWindow != null} " +
                    "activeRunConfirmed=${previousSessionState.activeRunConfirmed} " +
                    "confirmedActiveMillis=${previousSessionState.confirmedActiveMillis}"
            )
            val update = SessionDetector.evaluate(
                previous = previousSessionState,
                foregroundPackage = foregroundPackage,
                foregroundSinceWallMillis = foregroundSample.foregroundSinceMillis,
                snapshot = activitySnapshot,
                wallNowMillis = now,
                elapsedNowMillis = elapsedNow,
                config = config,
                enabledStages = enabledStages,
                diagnostic = { message -> SessionDiagnostics.log(this, message) }
            )
            SessionDetector.saveState(this, update.state)
            SessionDiagnostics.log(
                this,
                "detector result classification=${update.classification} sessionActive=${update.active} " +
                    "sessionMinutes=${update.sessionMinutes} " +
                    "confirmedActiveMillis=${update.state.confirmedActiveMillis} " +
                    "pendingWindow=${update.state.pendingWindow != null} " +
                    "activeRunConfirmed=${update.state.activeRunConfirmed}"
            )
            SessionDiagnostics.log(
                this,
                "MonitoringPreferences.updateSession(sessionMinutes=${update.sessionMinutes}, " +
                    "sessionActive=${update.active}, sampledAtWallMs=$now)"
            )
            val countingSession =
                update.active &&
                    update.classification == NetworkActivityClassification.ACTIVE &&
                    update.state.activeRunConfirmed
            MonitoringPreferences.updateSession(
                this,
                update.sessionMinutes,
                update.active,
                countingSession,
                now
            )

            val remindersCanPost = SessionAlertNotifier.canPostNotifications(this)
            val monitoringStatus = when {
                !foregroundSample.available ->
                    "Usage Access readings are unavailable. Check Usage Access in Settings."
                enabledStages.isNotEmpty() && !remindersCanPost ->
                    "Session interventions are ready, but notifications are blocked. Check permission and channel settings."
                config.samplingIntervalSeconds >= config.idleGapMinutes * 60 ->
                    "For session timing, set the sampling interval shorter than the idle gap."
                networkSnapshot == null ->
                    "Network statistics are unavailable; confirmed activity time is paused."
                update.active && update.classification == NetworkActivityClassification.ACTIVE ->
                    "Network-confirmed active time: ${update.sessionMinutes} min."
                update.active ->
                    "Recent network-confirmed session: ${update.sessionMinutes} active min; idle grace is running."
                update.classification == NetworkActivityClassification.ACTIVE ->
                    "Confirming network activity with a second fresh sample."
                foregroundPackage != null ->
                    "Waiting for qualifying activity from the foreground app."
                else -> "No monitored app is currently in the foreground."
            }
            MonitoringPreferences.setStatus(this, monitoringStatus)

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
                }.onFailure { error ->
                    Log.e(SessionDiagnostics.TAG, "cycleId=$cycleId session reminder failed", error)
                    MonitoringPreferences.setStatus(
                        this,
                        "A reminder could not be posted. Check notification permission and channel settings."
                    )
                }
            }

            val budgetConfigResult = runCatching { BudgetPreferences.load(this) }
            budgetConfigResult.exceptionOrNull()?.let { error ->
                Log.e(SessionDiagnostics.TAG, "cycleId=$cycleId BudgetPreferences.load failed", error)
            }
            val budgetConfig = budgetConfigResult.getOrNull()
            if (networkSnapshot != null && budgetConfig != null) {
                runCatching {
                    BudgetAlertNotifier.evaluate(this, networkSnapshot, budgetConfig)
                }.onFailure { error ->
                    Log.e(SessionDiagnostics.TAG, "cycleId=$cycleId budget alert evaluation failed", error)
                }
            }
            if (networkSnapshot?.totalBytes != null) {
                SessionDiagnostics.log(
                    this,
                    "MonitoringPreferences.updateSample(sessionMinutes=${update.sessionMinutes}, " +
                        "sessionActive=${update.active}, sampledAtWallMs=$now)"
                )
                MonitoringPreferences.updateSample(
                    this,
                    update.sessionMinutes,
                    update.active,
                    now,
                    networkSnapshot.totalBytes!!,
                    networkSnapshot.mobileBytes ?: 0L,
                    networkSnapshot.wifiBytes ?: 0L
                )
            }
        } catch (error: Exception) {
            Log.e(SessionDiagnostics.TAG, "cycleId=$cycleId sampling body FAILED", error)
            MonitoringPreferences.setStatus(
                this,
                "A monitoring reading failed. The service will retry."
            )
        }
        return intervalMillis
    }

    private fun logSchedulerState(
        event: String,
        cycleId: Long,
        delayMillis: Long,
        accepted: Boolean
    ) {
        val sampleHandler = handler
        val sampleWorker = worker
        val pendingCallback = when {
            sampleHandler == null -> "no_handler"
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ->
                sampleHandler.hasCallbacks(sampleRunnable).toString()
            else -> "unsupported_api"
        }
        val looperQuitting = when {
            sampleHandler == null -> "unknown_no_handler"
            accepted -> "false_post_accepted"
            else -> "true_post_rejected"
        }
        Log.d(
            SessionDiagnostics.TAG,
            "scheduler event=$event cycleId=$cycleId expectedNextCycleId=${cycleId + 1} " +
                "delayMs=$delayMillis accepted=$accepted hasPendingCallback=$pendingCallback " +
                "handlerPresent=${sampleHandler != null} " +
                "threadAlive=${sampleWorker?.isAlive == true} " +
                "looperThreadAlive=${sampleHandler?.looper?.thread?.isAlive == true} " +
                "looperQuitting=$looperQuitting"
        )
    }

    private fun stopMonitoring() {
        handler?.removeCallbacks(sampleRunnable)
        MonitoringPreferences.setRunning(this, false)
        notifyMonitoringStateChanged()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun notifyMonitoringStateChanged() {
        sendBroadcast(Intent(ACTION_MONITORING_STATE_CHANGED).setPackage(packageName))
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
        notifyMonitoringStateChanged()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "app.unscroll.monitoring.START"
        const val ACTION_STOP = "app.unscroll.monitoring.STOP"
        const val ACTION_SAMPLE_UPDATED = "app.unscroll.monitoring.SAMPLE_UPDATED"
        const val ACTION_MONITORING_STATE_CHANGED = "app.unscroll.monitoring.STATE_CHANGED"
        private const val CHANNEL_ID = "unscroll_monitoring"
        private const val NOTIFICATION_ID = 701
    }
}

internal fun resolveSamplingDelayMillis(
    configuredIntervalSeconds: Int?,
    fallbackIntervalSeconds: Int
): Long =
    (configuredIntervalSeconds ?: fallbackIntervalSeconds)
        .coerceIn(15, 300) * 1_000L