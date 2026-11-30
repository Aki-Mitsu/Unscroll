package app.unscroll.ui.alerts

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import app.unscroll.alerts.AlertNotificationReceiver
import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.ui.theme.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
internal fun AlertPreferencesSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var gentleReminder by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.GENTLE_REMINDER)) }
    var focusAlarm by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.FOCUS_ALARM)) }
    var breakPrompt by remember { mutableStateOf(AlertPreferences.enabled(context, AlertPreferences.BREAK_PROMPT)) }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        app.unscroll.ui.settings.SettingsSectionTitle(
            "Intervention Preferences",
            "Choose when and how Unscroll reminds you."
        )
        app.unscroll.ui.settings.SettingsCard {
            AlertStage(
                "Gentle Reminder (15 minutes)",
                "Subtle notification to check in on your session",
                "gentle",
                gentleReminder,
                Color(0xFFD9F7F1),
                Color(0xFF188A7E)
            ) {
                gentleReminder = it
                AlertPreferences.setEnabled(context, AlertPreferences.GENTLE_REMINDER, it)
            }
            SettingsDivider()
            AlertStage(
                "Friction Alarm (25 minutes)",
                "Sound and vibration prompt to pause scrolling",
                "friction",
                focusAlarm,
                Color(0xFFFFEBD5),
                Color(0xFFB45C00)
            ) {
                focusAlarm = it
                AlertPreferences.setEnabled(context, AlertPreferences.FOCUS_ALARM, it)
            }
            SettingsDivider()
            AlertStage(
                "Full-Screen Break Prompt (35 minutes)",
                "Full-screen pause invitation to step away",
                "break",
                breakPrompt,
                Color(0xFFE5E8FF),
                Color(0xFF4B5FDB)
            ) {
                breakPrompt = it
                AlertPreferences.setEnabled(context, AlertPreferences.BREAK_PROMPT, it)
            }
        }
    }
}

@Composable
internal fun TestNotificationCard() {
    val context = LocalContext.current
    var reminderAt by remember { mutableStateOf(AlertPreferences.testReminderAt(context)) }
    var reminderFeedback by remember { mutableStateOf<String?>(null) }

    fun refreshReminder() {
        reminderAt = AlertPreferences.testReminderAt(context)
    }

    fun scheduleAndRefresh() {
        AlertNotificationReceiver.schedule(context, 60_000L)
        reminderFeedback = "Test reminder scheduled for about one minute from now. Android may delay it."
        refreshReminder()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) scheduleAndRefresh()
        else reminderFeedback = "Allow notifications to receive the test reminder."
        refreshReminder()
    }

    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshReminder()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Test notification", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Check notification delivery. Android may delay the reminder under battery restrictions.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
                .background(Card).border(1.dp, Outline.copy(alpha = .35f), RoundedCornerShape(13.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                reminderFeedback ?: if (reminderAt > System.currentTimeMillis()) "Test reminder is scheduled." else "No test reminder is scheduled.",
                color = Ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            if (reminderAt > System.currentTimeMillis()) {
                Button(
                    onClick = {
                        AlertNotificationReceiver.cancel(context)
                        reminderFeedback = "Test reminder canceled."
                        refreshReminder()
                    },
                    modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE8EDFF),
                        contentColor = PrimaryActionBlue
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Cancel scheduled reminder", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = {
                        if (
                            Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                        ) {
                            permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else if (!context.notificationsEnabled()) {
                            context.openNotificationSettingsPage()
                        } else {
                            scheduleAndRefresh()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryActionBlue, contentColor = Color.White),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) { Text("Remind in 1 min", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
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
    icon: String,
    enabled: Boolean,
    iconBackground: Color,
    iconColor: Color,
    onEnabledChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        app.unscroll.ui.settings.SettingsIconTile(icon, iconBackground, iconColor, 32.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 10.sp, lineHeight = 13.sp)
        }
        Switch(
            checked = enabled,
            onCheckedChange = onEnabledChange,
            modifier = Modifier.size(width = 42.dp, height = 30.dp),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF2563EB),
                checkedBorderColor = Color(0xFF2563EB),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFD4D9E5),
                uncheckedBorderColor = Color(0xFF9AA4B2)
            )
        )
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
    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(.5.dp).background(Outline.copy(alpha = .35f)))
}
