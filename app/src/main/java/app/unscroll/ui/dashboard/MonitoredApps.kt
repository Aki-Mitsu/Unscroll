package app.unscroll.ui.dashboard

import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.theme.*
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun MonitoredApps(
    config: BudgetConfig,
    snapshot: UsageSnapshot?,
    filter: Int,
    onFilter: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val apps = snapshot?.apps.orEmpty().mapNotNull { reading ->
        val key = when (reading.name) {
            "TikTok" -> BudgetConfig.TIKTOK
            "Instagram" -> BudgetConfig.INSTAGRAM
            "Facebook" -> BudgetConfig.FACEBOOK
            else -> return@mapNotNull null
        }
        val icon = when (key) {
            BudgetConfig.TIKTOK -> "▶"
            BudgetConfig.INSTAGRAM -> "◎"
            else -> "f"
        }
        val tint = if (key == BudgetConfig.TIKTOK) Amber else Teal
        reading.toDisplay(icon, tint, key)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Monitored apps", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Android totals", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
        if (snapshot == null) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(14.dp)).padding(16.dp)) {
                Text("Usage readings unavailable", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Check Usage Access and Android's support for per-app network statistics.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                Text("Open Settings", color = Teal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onOpenSettings).padding(top = 10.dp))
            }
        } else if (!snapshot.hasInstalledApps) {
            Text("Install TikTok, Instagram, or Facebook to see their network totals.", color = Muted, fontSize = 13.sp)
        } else {
            apps.forEach { app ->
                val used = when (filter) { 1 -> app.mobileBytes; 2 -> app.wifiBytes; else -> app.totalBytes }
                val available = app.installed && used != null
                val cap = when (filter) {
                    1 -> config.mobileCapFor(app.budgetKey)
                    2 -> config.wifiCapFor(app.budgetKey)
                    else -> config.capFor(app.budgetKey)
                }
                val progress = if (available && cap > 0) (used!!.toDouble() / (cap * 1024.0 * 1024.0)).toFloat() else 0f
                AppCard(app, used, available, progress)
            }
        }
    }
}

@Composable
private fun AppCard(app: AppUsage, usedBytes: Long?, available: Boolean, progress: Float) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (app.budgetKey == BudgetConfig.TIKTOK) AmberContainer else GreenContainer), contentAlignment = Alignment.Center) {
                    Text(app.icon, color = app.tint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(app.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        when {
                            !app.installed -> "App not installed"
                            available -> "Today · Android network stats"
                            else -> "Network totals unavailable on this device"
                        },
                        color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                when {
                    !app.installed -> "—"
                    usedBytes == null -> "Unavailable"
                    else -> formatUsage(usedBytes)
                },
                color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium
            )
        }
        AppUsageProgress(progress)
    }
}

@Composable
private fun AppUsageProgress(progress: Float) {
    val bounded = progress.coerceIn(0f, 1f)
    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Track)) {
        Box(Modifier.fillMaxWidth(bounded).height(6.dp).clip(CircleShape).background(if (progress >= 1f) Amber else Teal))
    }
}
