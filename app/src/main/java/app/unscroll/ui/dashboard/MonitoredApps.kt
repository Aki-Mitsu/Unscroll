package app.unscroll.ui.dashboard

import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.theme.*
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap

private data class AppTarget(val name: String, val key: String, val fallbackIcon: String)

private val monitoredTargets = listOf(
    AppTarget("TikTok", BudgetConfig.TIKTOK, "▶"),
    AppTarget("Instagram", BudgetConfig.INSTAGRAM, "◎"),
    AppTarget("Facebook", BudgetConfig.FACEBOOK, "f")
)

@Composable
internal fun MonitoredApps(
    config: BudgetConfig,
    snapshot: UsageSnapshot?,
    monitoredAppKeys: Set<String>,
    filter: Int,
    onFilter: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onManageAll: () -> Unit,
    usageMessage: String,
    refreshingUsage: Boolean,
    onRefreshUsage: () -> Unit
) {
    val selectedTargets = monitoredTargets.filter { it.key in monitoredAppKeys }

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                "Monitored Applications",
                color = Ink,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            SurfaceBadge(selectedTargets.size.toString())
            Text(
                "Manage All",
                color = HomeLinkBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onManageAll).padding(5.dp)
            )
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(SurfaceContainerLow)
                .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(3.dp)
        ) {
            listOf("All", "Mobile", "Wi-Fi").forEachIndexed { index, label ->
                val selected = filter == index
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Card else Color.Transparent)
                        .clickable { onFilter(index) }.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) HomeLinkBlue else Muted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                usageMessage,
                color = Muted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            Text(
                if (refreshingUsage) "Updating" else "Refresh",
                color = HomeLinkBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !refreshingUsage, onClick = onRefreshUsage).padding(5.dp)
            )
        }
        if (selectedTargets.isEmpty()) {
            Text(
                "No apps selected. Turn on an app in Settings to monitor its usage.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Card)
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            )
        }
        selectedTargets.forEach { target ->
            val reading = snapshot?.apps?.firstOrNull { it.name == target.name }
            AppDetailCard(
                target = target,
                reading = reading,
                mobileCapMb = config.mobileCapFor(target.key),
                filter = filter
            )
        }
        if (snapshot == null) {
            Text(
                "Per-app usage is unavailable. Check Usage Access and Android network statistics support.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.clickable(onClick = onOpenSettings).padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun SurfaceBadge(label: String) {
    Box(Modifier.size(22.dp).clip(CircleShape).background(HomeLinkTint), contentAlignment = Alignment.Center) {
        Text(label, color = HomeLinkBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AppDetailCard(
    target: AppTarget,
    reading: MonitoredAppUsage?,
    mobileCapMb: Int,
    filter: Int
) {
    val context = LocalContext.current
    val packageCandidates = when (target.key) {
        BudgetConfig.TIKTOK -> listOf("com.zhiliaoapp.musically", "com.zhiliaoapp.musically.go", "com.ss.android.ugc.trill")
        BudgetConfig.INSTAGRAM -> listOf("com.instagram.android", "com.instagram.lite")
        else -> listOf("com.facebook.katana", "com.facebook.lite")
    }
    val iconBitmap = remember(target.key) {
        packageCandidates.firstNotNullOfOrNull { packageName ->
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap().asImageBitmap() }.getOrNull()
        }
    }
    val mobileBytes = reading?.mobileBytes
    val wifiBytes = reading?.wifiBytes
    val capBytes = mobileCapMb.coerceAtLeast(0) * 1024L * 1024L
    val mobileRemaining = mobileBytes?.let { (capBytes - it).coerceAtLeast(0L) }
    val mobileExceeded = mobileBytes?.let { (it - capBytes).coerceAtLeast(0L) }
    val progress = if (filter != 2 && mobileBytes != null && mobileCapMb > 0) {
        (mobileBytes.toDouble() / capBytes).toFloat()
    } else null
    val highlightedLabel = if (filter == 2) "Wi-Fi used" else "Mobile used"
    val appAccent = when (target.key) {
        BudgetConfig.TIKTOK -> Color(0xFFA16207)
        BudgetConfig.FACEBOOK -> Teal
        else -> HomeLinkBlue
    }
    val status = when {
        reading?.installed == false -> "Not installed"
        reading == null -> "Unavailable"
        else -> "Installed"
    }
    val budgetAndBreakdown = when {
        reading == null -> "Usage unavailable"
        reading.installed == false -> "Not installed"
        filter == 2 && wifiBytes == null -> "Wi-Fi usage unavailable · no budget"
        filter == 2 -> "Wi-Fi usage only · no budget"
        mobileBytes == null -> "Mobile usage unavailable"
        mobileExceeded != null && mobileExceeded > 0L ->
            "Mobile left 0 MB · ${formatUsage(mobileExceeded)} over"
        else -> "Mobile left ${mobileRemaining?.let(::formatUsage) ?: "—"}"
    }
    val statusColor = if (reading?.installed == true) Teal else Muted
    val usageSummary = when {
        filter == 2 && wifiBytes != null -> formatUsage(wifiBytes)
        filter == 2 -> "Unavailable"
        mobileBytes != null -> formatUsage(mobileBytes)
        else -> "Unavailable"
    }

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(HomeLinkTint),
                contentAlignment = Alignment.Center
            ) {
                if (iconBitmap != null) {
                    Image(iconBitmap, contentDescription = "${target.name} icon", modifier = Modifier.size(34.dp))
                } else {
                    Text(target.fallbackIcon, color = HomeLinkBlue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(target.name, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(highlightedLabel, color = Muted, fontSize = 9.sp)
                Text(usageSummary, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                budgetAndBreakdown,
                color = Ink,
                fontSize = 9.sp,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(5.dp))
            Text(
                progress?.let { "${(it * 100).toInt()}%" } ?: "—",
                color = if (progress != null && progress >= 1f) HomeBudgetAmber else appAccent,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Text(
            if (filter == 2) "Wi-Fi usage is tracked separately without a budget"
            else "Daily mobile budget: $mobileCapMb MB",
            color = Muted,
            fontSize = 9.sp
        )
        if (progress != null) HomeProgressTrack(progress, appAccent)
    }
}

@Composable
private fun HomeProgressTrack(progress: Float?, accent: Color) {
    Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(HomeLinkTint)) {
        if (progress != null) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(7.dp).clip(CircleShape)
                    .background(if (progress >= 1f) HomeBudgetAmber else accent)
            )
        }
    }
}

private val HomeLinkBlue = Color(0xFF2563EB)
private val HomeLinkTint = Color(0xFFE0E7FF)
private val HomeBudgetAmber = Color(0xFFB45309)
