package app.unscroll.ui.alerts

import app.unscroll.ui.theme.*
import app.unscroll.domain.detection.DetectionConfig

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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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

@Composable
internal fun AlertsScreen(modifier: Modifier = Modifier, config: DetectionConfig) {
    var snoozed by remember { mutableStateOf(false) }
    var markedFalse by remember { mutableStateOf(false) }

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Escalating alerts", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Text("3 stages", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Text(
                "Detection settings: ${config.activeRateKbPerMinute} KB/min, ${config.samplingIntervalSeconds}s sampling, ${config.idleGapMinutes}m idle reset.",
                color = Muted,
                fontSize = 13.sp
            )
            AlertStage("♧", "Gentle reminder", "Silent notification banner", "15 min", GreenContainer, Color(0xFF315A55))
            AlertStage("◷", "Focus alarm", "Haptic chime via AlarmManager", "25 min", AmberContainer, Color(0xFF522C00))
            AlertStage("Ⅱ", "Take a break screen", "Full-screen pause prompt", "35 min", Color(0xFFFFDAD6), Color(0xFF93000B))
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Today’s triggers", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text("2 events", color = Muted, fontSize = 11.sp)
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("TikTok · 15m reminder", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("05:14 AM · 240 KB/min avg", color = Muted, fontSize = 11.sp)
                    }
                    StatusPill(if (snoozed) "Snoozed" else if (markedFalse) "Reviewed" else "Active", AmberContainer, Color(0xFF522C00))
                }
                Row(
                    Modifier.fillMaxWidth().border(width = 0.5.dp, color = Outline).padding(top = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { markedFalse = true }, enabled = !markedFalse) {
                        Text(if (markedFalse) "Marked" else "Mark false alarm", color = if (markedFalse) Muted else Ink, fontSize = 12.sp)
                    }
                    Button(
                        onClick = { snoozed = true },
                        enabled = !snoozed,
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White)
                    ) {
                        Text(if (snoozed) "Snoozed 5m" else "Snooze 5m", fontSize = 12.sp)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Instagram · 15m reminder", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("04:12 AM · Ended after 3m idle", color = Muted, fontSize = 11.sp)
                }
                StatusPill("Stopped", Color(0xFF7FFC97), Color(0xFF002109))
            }
        }
    }
}

@Composable
private fun AlertStage(icon: String, title: String, description: String, threshold: String, iconBackground: Color, iconColor: Color) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(iconBackground), contentAlignment = Alignment.Center) {
                Text(icon, color = iconColor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
            Column {
                Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = Muted, fontSize = 12.sp)
            }
        }
        Surface(color = Soft, shape = CircleShape) {
            Text(threshold, color = Ink, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
        }
    }
}

@Composable
internal fun StatusPill(label: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(label, color = foreground, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}
