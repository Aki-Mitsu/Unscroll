package app.unscroll.ui.settings

import app.unscroll.ui.alerts.StatusPill
import app.unscroll.ui.theme.*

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SettingsScreen(modifier: Modifier = Modifier) {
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
