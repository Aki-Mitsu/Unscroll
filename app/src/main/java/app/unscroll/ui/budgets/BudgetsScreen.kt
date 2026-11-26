package app.unscroll.ui.budgets

import app.unscroll.ui.theme.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun BudgetsScreen(modifier: Modifier = Modifier) {
    var tiktokCap by remember { mutableIntStateOf(250) }
    var instagramCap by remember { mutableIntStateOf(150) }
    var facebookCap by remember { mutableIntStateOf(150) }
    var studyZoneEnabled by remember { mutableStateOf(true) }

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daily budgets", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                Text("550 MB cap", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cellular cost estimate", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Based on ₱0.15 per MB mobile rate", color = Muted, fontSize = 13.sp)
                    }
                    Text("₱14.10", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CapSummary("Mobile cap", "150 MB / day", Modifier.weight(1f))
                    CapSummary("Wi-Fi cap", "400 MB / day", Modifier.weight(1f))
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Per-app limits", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text("Tap +/- to adjust", color = Muted, fontSize = 11.sp)
            }
            AppLimitCard("TikTok", "▶", "184 MB used today", tiktokCap, "Mobile: 75 MB", "Wi-Fi: 175 MB", Amber) {
                tiktokCap = (tiktokCap + it).coerceIn(50, 500)
            }
            AppLimitCard("Instagram", "◎", "94 MB used today", instagramCap, "Mobile: 50 MB", "Wi-Fi: 100 MB", Teal) {
                instagramCap = (instagramCap + it).coerceIn(50, 500)
            }
            AppLimitCard("Facebook", "f", "40 MB used today", facebookCap, "Mobile: 25 MB", "Wi-Fi: 125 MB", Teal) {
                facebookCap = (facebookCap + it).coerceIn(50, 500)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Study Zone Wi-Fi", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Stricter school limits", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Halves daily Wi-Fi allowance when connected to saved study networks.", color = Muted, fontSize = 13.sp)
                    }
                    StudyZoneSwitch(studyZoneEnabled, onToggle = { studyZoneEnabled = !studyZoneEnabled })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NetworkChip("Campus-WiFi")
                    NetworkChip("Library-5G")
                }
            }
        }
    }
}

@Composable
private fun CapSummary(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(Soft).padding(11.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun AppLimitCard(
    name: String,
    icon: String,
    used: String,
    cap: Int,
    mobile: String,
    wifi: String,
    accent: Color,
    onAdjust: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (name == "TikTok") AmberContainer else GreenContainer), contentAlignment = Alignment.Center) {
                    Text(icon, color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(used, color = Muted, fontSize = 11.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StepButton("−", "Decrease $name budget", enabled = cap > 50) { onAdjust(-25) }
                Text("$cap MB", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(64.dp), textAlign = TextAlign.Center)
                StepButton("+", "Increase $name budget", enabled = cap < 500) { onAdjust(25) }
            }
        }
        Row(
            Modifier.fillMaxWidth().border(width = 0.5.dp, color = Outline, shape = RoundedCornerShape(1.dp)).padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(mobile, color = Muted, fontSize = 11.sp)
            Text(wifi, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun StepButton(label: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(if (enabled) Soft else Track)
            .border(1.dp, Outline, RoundedCornerShape(8.dp)).clickable(enabled = enabled, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(label, color = if (enabled) Ink else Muted, fontSize = 20.sp) }
}

@Composable
private fun StudyZoneSwitch(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.width(50.dp).height(30.dp).clip(CircleShape).background(if (enabled) Teal else Outline)
            .clickable(onClickLabel = "Toggle Study Zone Wi-Fi limits", onClick = onToggle).padding(4.dp),
        horizontalArrangement = if (enabled) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
private fun NetworkChip(label: String) {
    androidx.compose.material3.Surface(color = GreenContainer, shape = CircleShape) {
        Text(label, color = Color(0xFF315A55), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
    }
}
