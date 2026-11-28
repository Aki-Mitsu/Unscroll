package app.unscroll.ui.alerts

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.provider.Settings
import app.unscroll.alerts.AlertNotificationReceiver
import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.monitoring.UsageMonitoringService
import app.unscroll.data.local.preferences.MonitoringPreferences
import app.unscroll.domain.detection.DetectionConfig
import app.unscroll.ui.theme.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

@Composable
internal fun AlertsScreen(modifier: Modifier = Modifier, config: DetectionConfig) {
    val context = LocalContext.current
    var gentleReminder by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.GENTLE_REMINDER)) }
    var focusAlarm by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.FOCUS_ALARM)) }
    var breakPrompt by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.BREAK_PROMPT)) }
    var reminderAt by remember { mutableStateOf(AlertPreferences.testReminderAt(context)) }
    var reminderFeedback by remember { mutableStateOf<String?>(null) }
    var monitoring by remember { mutableStateOf(MonitoringPreferences.isRunning(context)) }
    var sessionActive by remember { mutableStateOf(MonitoringPreferences.isActive(context)) }
    var sessionMinutes by remember { mutableStateOf(MonitoringPreferences.sessionMinutes(context)) }
    var monitoringStatus by remember { mutableStateOf(MonitoringPreferences.status(context)) }

    fun refreshReminder() {
        reminderAt = AlertPreferences.testReminderAt(context)
    }

    fun refreshMonitoring() {
        monitoring = MonitoringPreferences.isRunning(context)
        sessionActive = MonitoringPreferences.isActive(context)
        sessionMinutes = MonitoringPreferences.sessionMinutes(context)
        monitoringStatus = MonitoringPreferences.status(context)
    }

    fun scheduleTestReminderAndRefresh() {
        scheduleTestReminder(context)
        reminderFeedback = "Test reminder scheduled for about one minute from now. Android may delay it."
        refreshReminder()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            scheduleTestReminderAndRefresh()
        } else {
            reminderFeedback = "Allow notifications to receive the test reminder."
        }
        refreshReminder()
    }

    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshReminder()
                refreshMonitoring()
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                refreshMonitoring()
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(UsageMonitoringService.ACTION_SAMPLE_UPDATED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Alerts", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Choose which reminders to send while the Home monitor is running.",
                color = Muted,
                fontSize = 13.sp
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
            ) {
                AlertStage(
                    "Gentle reminder", "Notification at 15 minutes", "15 min",
                    gentleReminder, GreenContainer, Color(0xFF315A55)
                ) {
                    gentleReminder = it
                    AlertPreferences.setEnabled(context, AlertPreferences.GENTLE_REMINDER, it)
                }
                SettingsDivider()
                AlertStage(
                    "Focus alarm", "Notification at 25 minutes", "25 min",
                    focusAlarm, AmberContainer, Color(0xFF522C00)
                ) {
                    focusAlarm = it
                    AlertPreferences.setEnabled(context, AlertPreferences.FOCUS_ALARM, it)
                }
                SettingsDivider()
                AlertStage(
                    "Take a break", "Pause prompt at 35 minutes", "35 min",
                    breakPrompt, Color(0xFFFFDAD6), Color(0xFF93000B)
                ) {
                    breakPrompt = it
                    AlertPreferences.setEnabled(context, AlertPreferences.BREAK_PROMPT, it)
                }
            }
            Text(
                "These options are saved on this device and checked against estimated session duration while monitoring runs.",
                color = Muted,
                fontSize = 12.sp
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Test notification", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Schedule a test notification to check delivery. Android may delay it while battery-saving restrictions are active.",
                color = Muted,
                fontSize = 13.sp
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    reminderFeedback ?: if (reminderAt > System.currentTimeMillis()) {
                        "Test reminder is scheduled."
                    } else {
                        "No test reminder is scheduled."
                    },
                    color = Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= 33 &&
                                ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            } else if (!context.notificationsEnabled()) {
                                context.openNotificationSettingsPage()
                            } else {
                                scheduleTestReminderAndRefresh()
                            }
                        },
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White)
                    ) { Text("Remind in 1 min", fontSize = 12.sp) }
                    if (reminderAt > System.currentTimeMillis()) {
                        androidx.compose.material3.TextButton(onClick = {
                            AlertNotificationReceiver.cancel(context)
                            reminderFeedback = "Test reminder canceled."
                            refreshReminder()
                        }) { Text("Cancel", color = Teal, fontSize = 12.sp) }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Session activity", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                StatusPill(
                    if (!monitoring) "Stopped" else if (sessionActive) "Session active" else "Monitoring",
                    if (monitoring) GreenContainer else Soft,
                    if (monitoring) Color(0xFF315A55) else Muted
                )
            }
            Text(
                when {
                    !monitoring -> "Start monitoring from Home to enable session alerts."
                    sessionActive -> "Current monitored app session: $sessionMinutes min."
                    else -> "Monitoring is running. No monitored social app is currently in the foreground."
                },
                color = Ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                monitoringStatus.ifBlank {
                    "Session timing follows foreground app events; notification delivery depends on Android notification and battery settings."
                },
                color = Muted,
                fontSize = 13.sp
            )
            Text(
                "Checks every ${config.samplingIntervalSeconds}s · session ends after ${config.idleGapMinutes}m idle. Each enabled threshold can notify once per session.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}

private fun scheduleTestReminder(context: Context) {
    AlertNotificationReceiver.schedule(context, 60_000L)
}

private fun Context.notificationsEnabled(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.N ||
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).areNotificationsEnabled()

private fun Context.openNotificationSettingsPage() {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    } else {
        Intent("android.settings.APP_NOTIFICATION_SETTINGS")
            .putExtra("app_package", packageName)
            .putExtra("android.provider.extra.APP_PACKAGE", packageName)
    }
    runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

@Composable
private fun AlertStage(
    title: String,
    description: String,
    threshold: String,
    enabled: Boolean,
    iconBackground: Color,
    iconColor: Color,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Text(threshold.substringBefore(' '), color = iconColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 12.sp)
        }
        Switch(checked = enabled, onCheckedChange = onEnabledChange)
    }
}

@Composable
internal fun StatusPill(label: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(label, color = foreground, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(0.5.dp).background(Outline))
}