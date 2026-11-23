package com.Akimitsu.unscroll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.Akimitsu.unscroll.ui.theme.UnscrollTheme

private val Teal = Color(0xFF005C55)
private val Ink = Color(0xFF0B1C30)
private val Muted = Color(0xFF53615F)
private val Canvas = Color(0xFFF8F9FF)
private val Card = Color.White
private val Outline = Color(0xFFBDC9C6)
private val Soft = Color(0xFFEFF4FF)
private val Track = Color(0xFFE5EEFF)
private val Amber = Color(0xFF904D00)
private val AmberContainer = Color(0xFFFFDCC3)
private val GreenContainer = Color(0xFFC5E6E1)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UnscrollTheme(dynamicColor = false) {
                Dashboard()
            }
        }
    }
}

@Composable
private fun Dashboard() {
    var paused by remember { mutableStateOf(false) }
    var breakStarted by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var selectedNav by remember { mutableIntStateOf(0) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Canvas)
            .padding(WindowInsets.navigationBars.asPaddingValues())
    ) {
        TopBar(paused)
        when (selectedNav) {
            1 -> BudgetsScreen(Modifier.weight(1f))
            2 -> AlertsScreen(Modifier.weight(1f))
            3 -> SettingsScreen(Modifier.weight(1f))
            else -> Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                MeterCard(
                    paused = paused,
                    breakStarted = breakStarted,
                    onBreak = { breakStarted = true },
                    onPause = { paused = !paused }
                )
                NetworkBudgets()
                MonitoredApps(selectedFilter, onFilter = { selectedFilter = it })
                if (breakStarted) {
                    Surface(
                        color = Ink,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("5-minute break started. Step away from the feed.", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            TextButton(onClick = { breakStarted = false }) { Text("Dismiss", color = Color(0xFF80D5CB)) }
                        }
                    }
                }
            }
        }
        BottomBar(selectedNav, onSelect = { selectedNav = it })
    }
}

@Composable
private fun TopBar(paused: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Canvas)
            .border(width = 0.5.dp, color = Outline)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Teal), contentAlignment = Alignment.Center) {
                Text("⌛", color = Color.White, fontSize = 21.sp)
            }
            Column {
                Text("Unscroll", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Today, Nov 23", color = Muted, fontSize = 11.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(color = GreenContainer, shape = CircleShape) {
                Text(if (paused) "Ⅱ Paused" else "⌁ Campus-WiFi", color = Color(0xFF315A55), fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp))
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Card).border(1.dp, Outline, CircleShape), contentAlignment = Alignment.Center) {
                Text("♧", color = Ink, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun MeterCard(paused: Boolean, breakStarted: Boolean, onBreak: () -> Unit, onPause: () -> Unit) {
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
private fun NetworkBudgets() {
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

private data class AppUsage(
    val name: String,
    val icon: String,
    val status: String,
    val all: String,
    val mobile: String,
    val wifi: String,
    val allTime: String,
    val mobileTime: String,
    val wifiTime: String,
    val progress: Float,
    val tint: Color = Teal
)

@Composable
private fun MonitoredApps(filter: Int, onFilter: (Int) -> Unit) {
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
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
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

@Composable
private fun BudgetsScreen(modifier: Modifier = Modifier) {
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
                Text("$cap MB", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(64.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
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
    Surface(color = GreenContainer, shape = CircleShape) {
        Text(label, color = Color(0xFF315A55), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
    }
}

@Composable
private fun AlertsScreen(modifier: Modifier = Modifier) {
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
private fun StatusPill(label: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(label, color = foreground, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Text("Settings", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Android permissions", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
            ) {
                PermissionRow("Usage Access", "Reads per-app byte counts", "Granted", Color(0xFF7FFC97), Color(0xFF002109))
                SettingsDivider()
                PermissionRow("Notifications", "Delivers 15m and 25m alerts", "Granted", Color(0xFF7FFC97), Color(0xFF002109))
                SettingsDivider()
                PermissionRow("Battery optimization", "Keeps background monitor alive", "Unrestricted", GreenContainer, Color(0xFF315A55))
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Detection engine", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
            ) {
                SettingValueRow("Activity threshold", "Minimum rate for active scroll", "200 KB/min", true)
                SettingsDivider()
                SettingValueRow("Sampling interval", "30s during active sessions", "60 sec")
                SettingsDivider()
                SettingValueRow("Idle gap reset", "Quiet period that ends session", "3 min")
            }
        }

        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Soft).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text("✓", color = Teal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("100% on-device monitoring", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Unscroll reads only byte counters from Android NetworkStatsManager. No packet contents or usage logs leave your phone.",
                    color = Muted, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun PermissionRow(title: String, description: String, status: String, pillColor: Color, pillText: Color) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.width(8.dp))
        StatusPill(status, pillColor, pillText)
    }
}

@Composable
private fun SettingValueRow(title: String, description: String, value: String, emphasize: Boolean = false) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 13.sp)
        }
        Spacer(Modifier.width(8.dp))
        Text(value, color = if (emphasize) Teal else Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().height(0.5.dp).background(Outline))
}
