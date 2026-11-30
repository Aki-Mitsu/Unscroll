package app.unscroll.ui.settings

import app.unscroll.domain.detection.DetectionConfig
import app.unscroll.ui.alerts.InterventionStage
import app.unscroll.ui.alerts.TestNotificationCard
import app.unscroll.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.size

@Composable
internal fun SettingsAdvancedSection(
    config: DetectionConfig,
    onConfigChange: (DetectionConfig) -> Unit,
    onTestIntervention: (InterventionStage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape)
                .background(CardSurface).border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsIconTile("advanced", Color(0xFFE8EDFF), Color(0xFF2563EB), 32.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Advanced Monitoring", color = Ink, style = CardTitleStyle)
                Text("Sampling, idle reset, and intervention tests", color = Muted, style = SmallLabelStyle)
            }
            SettingsGlyph(if (expanded) "collapse" else "expand", Teal, Modifier.size(18.dp))
        }

        if (expanded) {
            SettingsCard {
                SettingsControl(
                    "Sampling interval",
                    "Keep shorter than the idle gap",
                    "${config.samplingIntervalSeconds} sec",
                    canDecrease = config.samplingIntervalSeconds > 15,
                    canIncrease = config.samplingIntervalSeconds < 300 &&
                        config.samplingIntervalSeconds + 15 < config.idleGapMinutes * 60,
                    onDecrease = { onConfigChange(config.copy(samplingIntervalSeconds = config.samplingIntervalSeconds - 15)) },
                    onIncrease = { onConfigChange(config.copy(samplingIntervalSeconds = config.samplingIntervalSeconds + 15)) }
                )
                SettingsDivider()
                SettingsControl(
                    "Idle gap reset",
                    "Must stay longer than the sampling interval",
                    "${config.idleGapMinutes} min",
                    canDecrease = config.idleGapMinutes > 1 &&
                        config.samplingIntervalSeconds < (config.idleGapMinutes - 1) * 60,
                    canIncrease = config.idleGapMinutes < 15,
                    onDecrease = { onConfigChange(config.copy(idleGapMinutes = config.idleGapMinutes - 1)) },
                    onIncrease = { onConfigChange(config.copy(idleGapMinutes = config.idleGapMinutes + 1)) }
                )
                SettingsDivider()
                SettingsControl(
                    "Activity threshold",
                    "Minimum network activity to count as scrolling",
                    "${config.activityThresholdKbPerMinute} KB/min",
                    canDecrease = config.activityThresholdKbPerMinute > 50,
                    canIncrease = config.activityThresholdKbPerMinute < 1_000,
                    onDecrease = {
                        onConfigChange(config.copy(activityThresholdKbPerMinute = config.activityThresholdKbPerMinute - 50))
                    },
                    onIncrease = {
                        onConfigChange(config.copy(activityThresholdKbPerMinute = config.activityThresholdKbPerMinute + 50))
                    }
                )
            }
            TestNotificationCard()
            InterventionTestControls(onTestIntervention)
        }
    }
}

@Composable
private fun InterventionTestControls(onTest: (InterventionStage) -> Unit) {
    SettingsCard {
        Column(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Intervention Tests", color = Ink, style = CardTitleStyle)
            Text(
                "Send a test notification now, then tap it to open the preview. This does not wait for 25 or 35 minutes or change a real session.",
                color = Muted, style = SupportingTextStyle.copy(lineHeight = 14.sp)
            )
            InterventionStage.entries.forEach { stage ->
                val label = when (stage) {
                    InterventionStage.GENTLE_REMINDER -> "Test Gentle Reminder (15 minutes)"
                    InterventionStage.FRICTION_ALARM -> "Test Friction Alarm (25 minutes)"
                    InterventionStage.FULL_BREAK -> "Test Full Break (35 minutes)"
                }
                Button(
                    onClick = { onTest(stage) },
                    modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE8EDFF),
                        contentColor = Color(0xFF2454C6)
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 12.dp, vertical = 7.dp
                    )
                ) {
                    Text(label, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}
