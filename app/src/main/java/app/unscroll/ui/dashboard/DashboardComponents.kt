package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.*
import app.unscroll.ui.theme.NumericFamily
import app.unscroll.domain.detection.DetectionConfig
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun MeterCard(
    onBreak: () -> Unit,
    paused: Boolean,
    onPause: () -> Unit,
    config: DetectionConfig
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text("Doomscroll Meter", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Estimated from active feed traffic", color = Muted, fontSize = 14.sp)
            }
            Surface(color = AmberContainer, shape = CircleShape) {
                Text("◷  18m session", color = OnAmberContainer, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(144.dp), contentAlignment = Alignment.BottomCenter) {
            Canvas(Modifier.width(224.dp).height(128.dp)) {
                val strokeWidth = 14.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height * 2 - strokeWidth)
                drawArc(Track, 180f, 180f, false, topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, strokeWidth / 2), size = arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
                drawArc(Teal, 180f, 122f, false, topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, strokeWidth / 2), size = arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(bottom = 2.dp)) {
                Text("1h 42m", color = Ink, fontFamily = NumericFamily, fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp, lineHeight = 36.sp)
                Text("318 / 550 MB today", color = Muted, fontFamily = NumericFamily, fontSize = 12.sp, lineHeight = 16.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Threshold("15m", "Remind", true, Modifier.weight(1f))
            Threshold("25m", "Alarm", false, Modifier.weight(1f))
            Threshold("35m", "Break", false, Modifier.weight(1f))
        }
        Surface(color = SurfaceContainerLow, shape = RoundedCornerShape(12.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("ⓘ", color = Amber, fontSize = 18.sp)
                Text(
                    "Configured: check every ${config.samplingIntervalSeconds}s · Active at ${config.activeRateKbPerMinute} KB/min · Reset after ${config.idleGapMinutes}m idle",
                    color = Ink,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onBreak,
                modifier = Modifier.weight(1f).height(44.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
            ) { Text("Take 5m break", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
            Surface(
                modifier = Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onPause),
                color = Card, shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Outline)
            ) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (paused) "▶" else "Ⅱ", color = Teal, fontSize = 16.sp)
                    Text(if (paused) "Resume" else "Pause", color = Teal, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun Threshold(time: String, label: String, active: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(8.dp)).background(if (active) AmberContainer else SurfaceContainerLow)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(time, color = if (active) OnAmberContainer else Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        Text(label, color = if (active) OnAmberContainer else Muted, fontSize = 11.sp)
    }
}

@Composable
internal fun NetworkBudgets() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Network budgets", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Study Zone active", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BudgetCard("Mobile Data", "94 MB", "of 150 MB · ₱14.10 est.", 0.63f, "▮", Modifier.weight(1f))
            BudgetCard("Wi-Fi", "224 MB", "of 400 MB · Campus", 0.56f, "wifi", Modifier.weight(1f))
        }
    }
}

@Composable
internal fun WifiIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val outerArc = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.42f)
            quadraticTo(
                size.width * 0.5f, size.height * 0.07f,
                size.width * 0.88f, size.height * 0.42f
            )
        }
        val innerArc = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.29f, size.height * 0.62f)
            quadraticTo(
                size.width * 0.5f, size.height * 0.43f,
                size.width * 0.71f, size.height * 0.62f
            )
        }
        drawPath(outerArc, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawPath(innerArc, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawCircle(
            color,
            radius = 1.5.dp.toPx(),
            center = Offset(size.width * 0.5f, size.height * 0.78f)
        )
    }
}

@Composable
private fun BudgetCard(title: String, amount: String, detail: String, progress: Float, icon: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Muted, fontSize = 12.sp)
            if (icon == "wifi") WifiIcon(Teal) else Text(icon, color = Teal, fontSize = 18.sp)
        }
        Text(amount, color = Ink, fontFamily = NumericFamily, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp)
        Text(detail, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        ProgressTrack(progress, height = 8.dp)
    }
}

@Composable
private fun ProgressTrack(progress: Float, height: androidx.compose.ui.unit.Dp = 6.dp) {
    Box(Modifier.fillMaxWidth().height(height).clip(CircleShape).background(Track)) {
        Box(Modifier.fillMaxWidth(progress).height(height).clip(CircleShape).background(Teal))
    }
}

@Composable
internal fun MonitoredApps(filter: Int, onFilter: (Int) -> Unit) {
    val apps = listOf(
        AppUsage("TikTok", "▶", "240 KB/min · Active 18m", "184 MB", "52 MB", "132 MB", "~58m scroll", "~16m scroll", "~42m scroll", .74f, .69f, .66f, Amber),
        AppUsage("Instagram", "◎", "Idle · Last active 42m ago", "94 MB", "28 MB", "66 MB", "~29m scroll", "~9m scroll", "~20m scroll", .47f, .56f, .44f),
        AppUsage("Facebook", "f", "Idle · Within budget", "40 MB", "14 MB", "26 MB", "~15m scroll", "~5m scroll", "~10m scroll", .27f, .28f, .26f)
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Monitored apps", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("3 active", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceContainerLow).border(1.dp, Outline, RoundedCornerShape(12.dp)).padding(4.dp)) {
            listOf("All", "Mobile", "Wi-Fi").forEachIndexed { index, label ->
                val selected = filter == index
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(if (selected) Card else Color.Transparent)
                        .then(if (selected) Modifier.border(1.dp, Outline, RoundedCornerShape(8.dp)) else Modifier)
                        .clickable { onFilter(index) }.padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label, color = if (selected) Teal else Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium) }
            }
        }
        apps.forEach { app ->
            val usage = when (filter) { 1 -> app.mobile; 2 -> app.wifi; else -> app.all }
            val time = when (filter) { 1 -> app.mobileTime; 2 -> app.wifiTime; else -> app.allTime }
            val progress = when (filter) { 1 -> app.mobileProgress; 2 -> app.wifiProgress; else -> app.allProgress }
            AppCard(app, usage, time, progress)
        }
    }
}

@Composable
private fun AppCard(app: AppUsage, usage: String, time: String, progress: Float) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (app.name == "TikTok") AmberContainer else GreenContainer),
                    contentAlignment = Alignment.Center
                ) { Text(app.icon, color = app.tint, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                Column {
                    Text(app.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(app.status, color = if (app.name == "TikTok") Amber else Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(usage, color = Ink, fontFamily = NumericFamily, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(time, color = Muted, fontSize = 11.sp)
            }
        }
        ProgressTrack(progress)
    }
}

@Composable
internal fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card)
            .drawBehind { drawLine(Outline, androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(size.width, 0f), 0.5.dp.toPx()) }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        listOf("⌂" to "Home", "▤" to "Budgets", "♧" to "Alerts", "☷" to "Settings").forEachIndexed { index, item ->
            val isSelected = selected == index
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(index) }.padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier.clip(CircleShape).background(if (isSelected) GreenContainer else Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (index == 2) {
                    BellIcon(color = if (isSelected) OnGreenContainer else Muted)
                } else {
                    Text(item.first, color = if (isSelected) OnGreenContainer else Muted, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                }
                Text(item.second, color = if (isSelected) Teal else Muted, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium)
            }
        }
    }
}
