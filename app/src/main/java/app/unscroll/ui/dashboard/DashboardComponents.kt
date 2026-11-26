package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.*

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable

@Composable
internal fun MeterCard(paused: Boolean, breakStarted: Boolean, onBreak: () -> Unit, onPause: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(18.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text("Doomscroll Meter", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Estimated from active feed traffic", color = Muted, fontSize = 13.sp)
            }
            Surface(color = AmberContainer, shape = CircleShape) {
                Text("◷  18m session", color = Color(0xFF522C00), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.fillMaxWidth(0.78f).height(135.dp)) {
                val strokeWidth = 16.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height * 2 - strokeWidth)
                drawArc(Track, 180f, 180f, false, topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, strokeWidth / 2), size = arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                drawArc(Teal, 180f, 122f, false, topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, strokeWidth / 2), size = arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 2.dp)) {
                Text("1h 42m", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                Text("318 / 550 MB today", color = Muted, fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Threshold("15m", "Remind", true, Modifier.weight(1f))
            Threshold("25m", "Alarm", false, Modifier.weight(1f))
            Threshold("35m", "Break", false, Modifier.weight(1f))
        }
        Surface(color = Soft, shape = RoundedCornerShape(10.dp)) {
            Text(
                if (paused) "Monitoring paused · Resume when you're ready" else "ⓘ  TikTok active · Gentle reminder sent at 15m",
                color = Ink, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onBreak,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = Color.White)
            ) { Text(if (breakStarted) "Break started" else "Take 5m break", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
            Surface(
                modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(11.dp)).clickable(onClick = onPause),
                color = Card, shape = RoundedCornerShape(11.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(if (paused) "▶  Resume" else "Ⅱ  Pause", color = Teal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Threshold(time: String, label: String, active: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(7.dp)).background(if (active) AmberContainer else Soft).padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(time, color = if (active) Color(0xFF522C00) else Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(label, color = if (active) Color(0xFF522C00) else Muted, fontSize = 10.sp)
    }
}

@Composable
internal fun NetworkBudgets() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Network budgets", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Study Zone active", color = Muted, fontSize = 11.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BudgetCard("Mobile Data", "94 MB", "of 150 MB · ₱14.10 est.", 0.63f, "▮", Modifier.weight(1f))
            BudgetCard("Wi-Fi", "224 MB", "of 400 MB · Campus", 0.56f, "⌁", Modifier.weight(1f))
        }
    }
}

@Composable
private fun BudgetCard(title: String, amount: String, detail: String, progress: Float, icon: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Muted, fontSize = 11.sp)
            Text(icon, color = Teal, fontSize = 17.sp)
        }
        Text(amount, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        ProgressTrack(progress)
    }
}

@Composable
private fun ProgressTrack(progress: Float) {
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Track)) {
        Box(Modifier.fillMaxWidth(progress).height(7.dp).clip(CircleShape).background(Teal))
    }
}

@Composable
internal fun MonitoredApps(filter: Int, onFilter: (Int) -> Unit) {
    val apps = listOf(
        AppUsage("TikTok", "▶", "240 KB/min · Active 18m", "184 MB", "52 MB", "132 MB", "~58m scroll", "~16m scroll", "~42m scroll", .74f, Amber),
        AppUsage("Instagram", "◎", "Idle · Last active 42m ago", "94 MB", "28 MB", "66 MB", "~29m scroll", "~9m scroll", "~20m scroll", .47f),
        AppUsage("Facebook", "f", "Idle · Within budget", "40 MB", "14 MB", "26 MB", "~15m scroll", "~5m scroll", "~10m scroll", .27f)
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Monitored apps", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("3 active", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Soft).padding(4.dp)) {
            listOf("All", "Mobile", "Wi-Fi").forEachIndexed { index, label ->
                val selected = filter == index
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(9.dp)).background(if (selected) Card else Color.Transparent)
                        .then(if (selected) Modifier.border(1.dp, Outline, RoundedCornerShape(9.dp)) else Modifier)
                        .clickable { onFilter(index) }.padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label, color = if (selected) Teal else Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
            }
        }
        apps.forEach { app ->
            val usage = when (filter) { 1 -> app.mobile; 2 -> app.wifi; else -> app.all }
            val time = when (filter) { 1 -> app.mobileTime; 2 -> app.wifiTime; else -> app.allTime }
            AppCard(app, usage, time)
        }
    }
}

@Composable
private fun AppCard(app: AppUsage, usage: String, time: String) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Box(
                    Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(if (app.name == "TikTok") AmberContainer else GreenContainer),
                    contentAlignment = Alignment.Center
                ) { Text(app.icon, color = if (app.name == "TikTok") Amber else Teal, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                Column {
                    Text(app.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(app.status, color = if (app.name == "TikTok") Amber else Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(usage, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(time, color = Muted, fontSize = 10.sp)
            }
        }
        ProgressTrack(app.progress)
    }
}

@Composable
internal fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card).border(0.5.dp, Outline).padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        listOf("⌂" to "Home", "▤" to "Budgets", "♧" to "Alerts", "☷" to "Settings").forEachIndexed { index, item ->
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(index) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(item.first, color = if (selected == index) Teal else Muted, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text(item.second, color = if (selected == index) Teal else Muted, fontSize = 10.sp, fontWeight = if (selected == index) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}
