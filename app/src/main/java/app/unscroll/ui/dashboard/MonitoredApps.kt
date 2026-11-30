package app.unscroll.ui.dashboard

import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsAppGlyph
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private data class AppTarget(val name: String, val key: String)

private val monitoredTargets = listOf(
    AppTarget("TikTok", BudgetConfig.TIKTOK),
    AppTarget("Instagram", BudgetConfig.INSTAGRAM),
    AppTarget("Facebook", BudgetConfig.FACEBOOK)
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
    refreshingUsage: Boolean,
    onRefreshUsage: () -> Unit
) {
    val selectedTargets = monitoredTargets.filter { it.key in monitoredAppKeys }
    val combinedMobileBytes = snapshot?.mobileBytesFor(monitoredAppKeys)
    val combinedMobileCapMb = monitoredAppKeys.sumOf(config::mobileCapFor)
    val combinedWifiBytes = snapshot?.wifiBytesFor(monitoredAppKeys)

    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                "Monitored Applications",
                color = Ink,
                style = SectionHeadingStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "Manage All",
                color = HomeLinkBlue,
                style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onManageAll).padding(5.dp)
            )
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(SurfaceContainerLow)
                .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(10.dp)).padding(3.dp)
        ) {
            listOf("Mobile", "Wi-Fi").forEachIndexed { index, label ->
                val selected = filter == index
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Card else Color.Transparent)
                        .clickable { onFilter(index) }.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (selected) HomeLinkBlue else Muted, style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (filter == 1) "Today's Wi-Fi usage" else "Today's cellular data usage",
                color = Muted,
                style = SupportingTextStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )
            Text(
                if (refreshingUsage) "Updating" else "Refresh",
                color = HomeLinkBlue,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = !refreshingUsage, onClick = onRefreshUsage).padding(5.dp)
            )
        }
        when {
            filter == 0 && combinedMobileBytes != null && combinedMobileCapMb > 0 ->
                CombinedNetworkBudgetSummary(
                    title = "Combined mobile budget",
                    usedBytes = combinedMobileBytes,
                    capMb = combinedMobileCapMb
                )
            filter == 1 && combinedWifiBytes != null ->
                CombinedNetworkBudgetSummary(
                    title = "Combined Wi-Fi budget",
                    usedBytes = combinedWifiBytes,
                    capMb = monitoredAppKeys.sumOf(config::wifiCapFor)
                )
        }
        if (selectedTargets.isEmpty()) {
            Text(
                "No apps selected. Turn on an app in Settings to monitor its usage.",
                color = Muted,
                style = SupportingTextStyle,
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
                wifiCapMb = config.wifiCapFor(target.key),
                filter = filter
            )
        }
        if (snapshot == null) {
            Text(
                "Per-app usage is unavailable. Check Usage Access and Android network statistics support.",
                color = Muted,
                style = SupportingTextStyle,
                modifier = Modifier.clickable(onClick = onOpenSettings).padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CombinedNetworkBudgetSummary(title: String, usedBytes: Long, capMb: Int) {
    val capBytes = capMb.coerceAtLeast(0) * 1024L * 1024L
    val progress = if (capBytes > 0L) usedBytes.toFloat() / capBytes else 0f
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(CardSurface)
            .border(1.dp, SubtleBorder, RoundedCornerShape(11.dp))
            .padding(horizontal = 11.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Ink, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
            Text(
                "${formatUsage(usedBytes)} / $capMb MB",
                color = if (progress >= 1f) HomeBudgetAmber else HomeLinkBlue,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        HomeProgressTrack(progress, if (progress >= 1f) HomeBudgetAmber else HomeLinkBlue)
    }
}

@Composable
private fun AppDetailCard(
    target: AppTarget,
    reading: MonitoredAppUsage?,
    mobileCapMb: Int,
    wifiCapMb: Int,
    filter: Int
) {
    val mobileBytes = reading?.mobileBytes
    val wifiBytes = reading?.wifiBytes
    val capBytes = mobileCapMb.coerceAtLeast(0) * 1024L * 1024L
    val mobileRemaining = mobileBytes?.let { (capBytes - it).coerceAtLeast(0L) }
    val mobileExceeded = mobileBytes?.let { (it - capBytes).coerceAtLeast(0L) }
    val wifiCapBytes = wifiCapMb.coerceAtLeast(0) * 1024L * 1024L
    val wifiRemaining = wifiBytes?.let { (wifiCapBytes - it).coerceAtLeast(0L) }
    val wifiExceeded = wifiBytes?.let { (it - wifiCapBytes).coerceAtLeast(0L) }
    val progress = when {
        filter == 0 && mobileBytes != null && mobileCapMb > 0 ->
            (mobileBytes.toDouble() / capBytes).toFloat()
        filter == 1 && wifiBytes != null && wifiCapMb > 0 ->
            (wifiBytes.toDouble() / wifiCapBytes).toFloat()
        else -> null
    }
    val highlightedLabel = if (filter == 1) "Wi-Fi used" else "Mobile used"
    val appAccent = monitoredAppAccent(target.key)
    val status = when {
        reading?.installed == false -> "Not installed"
        reading == null -> "Unavailable"
        else -> "Installed"
    }
    val budgetAndBreakdown = when {
        reading == null -> "Usage unavailable"
        reading.installed == false -> "Not installed"
        filter == 1 && wifiBytes == null -> "Wi-Fi usage unavailable"
        filter == 1 && wifiExceeded != null && wifiExceeded > 0L ->
            "Wi-Fi left 0 MB · ${formatUsage(wifiExceeded)} over"
        filter == 1 -> "Wi-Fi left ${wifiRemaining?.let(::formatUsage) ?: "—"}"
        mobileBytes == null -> "Mobile usage unavailable"
        mobileExceeded != null && mobileExceeded > 0L ->
            "Mobile left 0 MB · ${formatUsage(mobileExceeded)} over"
        else -> "Mobile left ${mobileRemaining?.let(::formatUsage) ?: "—"}"
    }
    val statusColor = if (reading?.installed == true) Teal else Muted
    val usageSummary = when {
        filter == 1 && wifiBytes != null -> formatUsage(wifiBytes)
        filter == 1 -> "Unavailable"
        mobileBytes != null -> formatUsage(mobileBytes)
        else -> "Unavailable"
    }

    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(appAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                SettingsAppGlyph(target.name, target.key, appAccent, Modifier.size(32.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(target.name, color = Ink, style = CardTitleStyle)
                Text(status, color = statusColor, style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium))
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(highlightedLabel, color = Muted, style = SmallLabelStyle)
                Text(usageSummary, color = Ink, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                budgetAndBreakdown,
                color = Ink,
                style = SmallLabelStyle,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(5.dp))
            Text(
                progress?.let { "${(it * 100).toInt()}%" } ?: "—",
                color = if (progress != null && progress >= 1f) HomeBudgetAmber else appAccent,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
            )
        }
        Text(
            if (filter == 1) "Daily Wi-Fi budget: $wifiCapMb MB"
            else "Daily mobile budget: $mobileCapMb MB",
            color = Muted,
            style = SmallLabelStyle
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
