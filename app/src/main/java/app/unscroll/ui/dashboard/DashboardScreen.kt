package app.unscroll.ui.dashboard

import app.unscroll.ui.alerts.AlertsScreen
import app.unscroll.ui.budgets.BudgetsScreen
import app.unscroll.data.local.preferences.SettingsPreferences
import app.unscroll.ui.settings.SettingsScreen
import app.unscroll.ui.theme.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas

@Composable
internal fun Dashboard() {
    val context = LocalContext.current
    var detectionConfig by remember { mutableStateOf(SettingsPreferences.load(context)) }
    var paused by remember { mutableStateOf(false) }
    var breakStarted by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var selectedNav by remember { mutableIntStateOf(0) }

    Box(
        Modifier.fillMaxSize().background(Canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 448.dp).fillMaxHeight()
                .background(Canvas)
                .padding(WindowInsets.systemBars.asPaddingValues())
        ) {
            TopBar(paused)
            when (selectedNav) {
                1 -> BudgetsScreen(Modifier.weight(1f))
                2 -> AlertsScreen(Modifier.weight(1f), detectionConfig)
                3 -> SettingsScreen(
                    modifier = Modifier.weight(1f),
                    config = detectionConfig,
                    onConfigChange = { updated ->
                        detectionConfig = updated
                        SettingsPreferences.save(context, updated)
                    }
                )
                else -> Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    MeterCard(
                        onBreak = { breakStarted = true },
                        paused = paused,
                        onPause = { paused = !paused },
                        config = detectionConfig
                    )
                    NetworkBudgets()
                    MonitoredApps(selectedFilter, onFilter = { selectedFilter = it })
                    if (breakStarted) {
                        Surface(color = InverseSurface, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "5-minute break timer started. Step away from the feed.",
                                    color = InverseOnSurface,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { breakStarted = false }) {
                                    Text("Dismiss", color = InversePrimary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            BottomBar(selectedNav, onSelect = { selectedNav = it })
        }
    }
}

@Composable
private fun TopBar(paused: Boolean) {
    Row(
        Modifier.fillMaxWidth().background(Canvas)
            .drawBehind { drawLine(Outline, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width, size.height), 0.5.dp.toPx()) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Teal), contentAlignment = Alignment.Center) {
                Text("⌛", color = Color.White, fontSize = 20.sp)
            }
            Column {
                Text("Unscroll", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
                Text("Today, Nov 23", color = Muted, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WifiNetworkLabel(paused)
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Card).border(1.dp, Outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                BellIcon()
            }
        }
    }
}

@Composable
internal fun BellIcon(color: Color = Ink) {
    Canvas(Modifier.size(20.dp)) {
        val width = size.width
        val height = size.height
        val strokeWidth = 1.6.dp.toPx()
        val bell = Path().apply {
            moveTo(width * 0.2f, height * 0.72f)
            lineTo(width * 0.3f, height * 0.62f)
            lineTo(width * 0.3f, height * 0.44f)
            quadraticTo(width * 0.3f, height * 0.2f, width * 0.5f, height * 0.2f)
            quadraticTo(width * 0.7f, height * 0.2f, width * 0.7f, height * 0.44f)
            lineTo(width * 0.7f, height * 0.62f)
            lineTo(width * 0.8f, height * 0.72f)
        }
        drawPath(bell, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        drawLine(color, androidx.compose.ui.geometry.Offset(width * 0.2f, height * 0.72f), androidx.compose.ui.geometry.Offset(width * 0.8f, height * 0.72f), strokeWidth, cap = StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(width * 0.43f, height * 0.82f), androidx.compose.ui.geometry.Offset(width * 0.57f, height * 0.82f), strokeWidth, cap = StrokeCap.Round)
    }
}
