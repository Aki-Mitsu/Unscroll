package app.unscroll.ui.budgets

import app.unscroll.ui.theme.*
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.ui.dashboard.formatUsage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun BudgetsScreen(
    modifier: Modifier = Modifier,
    config: BudgetConfig,
    onConfigChange: (BudgetConfig) -> Unit,
    usage: UsageSnapshot?,
    refreshingUsage: Boolean,
    onRefreshUsage: () -> Unit,
    onOpenSettings: () -> Unit
) {

    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daily budgets", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                TextButton(onClick = onRefreshUsage, enabled = !refreshingUsage) {
                    Text(if (refreshingUsage) "Updating…" else "Refresh")
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${config.totalDailyCapMb} MB total daily limit", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                usage?.sampledAtMillis?.takeIf { it > 0L }?.let { sampledAt ->
                    Text(
                        java.text.SimpleDateFormat("'Updated 'h:mm a", java.util.Locale.getDefault())
                            .format(java.util.Date(sampledAt)),
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
            Text(
                "Android may update per-app totals late. Mobile totals combine all SIMs, so compare the same SIM and day in Android Data usage; that screen is authoritative. Budgets are display targets and never restrict app traffic.",
                color = Muted,
                fontSize = 13.sp
            )
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Cellular cost estimate", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Example rate ₱0.15/MB · carrier rates vary", color = Muted, fontSize = 13.sp)
                    }
                    val mobileBytes = usage?.mobileBytes
                    Text(
                        if (mobileBytes == null) "—" else "₱${String.format(java.util.Locale.ROOT, "%.2f", mobileBytes / (1024.0 * 1024.0) * 0.15)}",
                        color = Ink, fontSize = 20.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CapSummary("Mobile cap", "${config.mobileDailyCapMb} MB / day", Modifier.weight(1f))
                    CapSummary("Wi-Fi cap", "${config.wifiDailyCapMb} MB / day", Modifier.weight(1f))
                }
                Text(
                    if (config.studyZoneEnabled) "Configured Study Zone target: ${config.studyZoneWifiCapMb} MB/day. Limits are informational; Unscroll does not block app traffic."
                    else "Study Zone is off; the full Wi-Fi target applies. Limits are informational.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        if (usage == null || !usage.mobileAvailable || !usage.wifiAvailable) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Soft).padding(12.dp)) {
                Text(
                    if (usage == null) "Usage readings unavailable" else "Some network readings unavailable",
                    color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
                Text(
                    if (usage == null) "Grant Usage Access and check whether this phone supports per-app network totals."
                    else "This phone may not provide every per-app network total. Unavailable values are left blank.",
                    color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)
                )
                Text("Open Settings", color = Teal, fontSize = 13.sp, modifier = Modifier.clickable(onClick = onOpenSettings).padding(top = 8.dp))
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Per-app limits", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text("May differ from device settings", color = Muted, fontSize = 11.sp)
            }
            AppLimitCard(
                "TikTok", "▶", usage?.apps?.firstOrNull { it.name == "TikTok" }, config.tiktokDailyMb,
                Amber
            ) { delta -> onConfigChange(config.withAppCap(BudgetConfig.TIKTOK, config.tiktokDailyMb + delta)) }
            AppLimitCard(
                "Instagram", "◎", usage?.apps?.firstOrNull { it.name == "Instagram" }, config.instagramDailyMb,
                Teal
            ) { delta -> onConfigChange(config.withAppCap(BudgetConfig.INSTAGRAM, config.instagramDailyMb + delta)) }
            AppLimitCard(
                "Facebook", "f", usage?.apps?.firstOrNull { it.name == "Facebook" }, config.facebookDailyMb,
                Teal
            ) { delta -> onConfigChange(config.withAppCap(BudgetConfig.FACEBOOK, config.facebookDailyMb + delta)) }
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
                        Text("Use a lower Wi-Fi target for study time. This prototype does not detect named networks or block traffic.", color = Muted, fontSize = 13.sp)
                    }
                    StudyZoneSwitch(config.studyZoneEnabled) {
                        onConfigChange(config.copy(studyZoneEnabled = !config.studyZoneEnabled))
                    }
                }
                val wifiBytes = usage?.wifiBytes
                Text(
                    if (wifiBytes == null) {
                        "${if (config.studyZoneEnabled) "Study Zone" else "Wi-Fi"} target: ${config.studyZoneWifiCapMb} MB/day · current use unavailable"
                    } else {
                        "Wi-Fi use: ${formatUsage(wifiBytes)} of ${config.studyZoneWifiCapMb} MB ${if (config.studyZoneEnabled) "Study Zone" else "daily"} target"
                    },
                    color = Muted,
                    fontSize = 12.sp
                )
                if (wifiBytes != null) {
                    BudgetProgress(
                        (wifiBytes.toDouble() / (config.studyZoneWifiCapMb.coerceAtLeast(1) * 1024.0 * 1024.0)).toFloat()
                    )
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
    reading: MonitoredAppUsage?,
    cap: Int,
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
                    Text(
                        when {
                            reading == null -> "Unavailable · $cap MB limit"
                            !reading.installed -> "Not installed · $cap MB limit"
                            reading.totalBytes == null -> "Network data unavailable · $cap MB limit"
                            else -> "${formatUsage(reading.totalBytes!!)} · $cap MB limit"
                        },
                        color = Muted, fontSize = 11.sp
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StepButton("−", "Decrease $name budget", enabled = cap > 50) { onAdjust(-25) }
                Text("$cap MB", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.width(64.dp), textAlign = TextAlign.Center)
                StepButton("+", "Increase $name budget", enabled = cap < 500) { onAdjust(25) }
            }
        }
        BudgetProgress(reading?.totalBytes?.let {
            (it.toDouble() / (cap.coerceAtLeast(1) * 1024.0 * 1024.0)).toFloat()
        } ?: 0f)
        Column(Modifier.fillMaxWidth().padding(top = 2.dp)) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(Outline))
            Row(
                Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Mobile: ${reading?.mobileBytes?.let(::formatUsage) ?: "—"}",
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Text(
                    "Wi-Fi: ${reading?.wifiBytes?.let(::formatUsage) ?: "—"}",
                    color = Muted,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Outline))
        }
    }
}

@Composable
private fun BudgetProgress(progress: Float) {
    val boundedProgress = progress.coerceIn(0f, 1f)
    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Track)) {
        Box(
            Modifier.fillMaxWidth(boundedProgress).height(6.dp).clip(CircleShape)
                .background(if (progress >= 1f) Amber else Teal)
        )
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
            .toggleable(value = enabled, role = Role.Switch, onValueChange = { onToggle() }).padding(4.dp),
        horizontalArrangement = if (enabled) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(22.dp).clip(CircleShape).background(Color.White))
    }
}
