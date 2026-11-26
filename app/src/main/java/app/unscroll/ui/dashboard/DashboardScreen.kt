package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.*
import app.unscroll.ui.alerts.AlertsScreen
import app.unscroll.ui.budgets.BudgetsScreen
import app.unscroll.ui.settings.SettingsScreen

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun Dashboard() {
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
