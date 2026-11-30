package app.unscroll.ui.alerts

import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
