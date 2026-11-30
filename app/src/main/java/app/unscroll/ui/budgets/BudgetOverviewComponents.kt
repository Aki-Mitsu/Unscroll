package app.unscroll.ui.budgets

import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.dashboard.formatUsage
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle
import app.unscroll.ui.theme.Track
import app.unscroll.ui.theme.Typography
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OverviewBlue = app.unscroll.ui.theme.PrimaryActionBlue
private val OverviewBlueTint = app.unscroll.ui.dashboard.HomeBlueTint
private val OverviewTeal = app.unscroll.ui.theme.Teal
private val OverviewAmber = app.unscroll.ui.dashboard.HomeAmber
private val OverviewAmberTint = app.unscroll.ui.dashboard.HomeAmberTint

private data class PlatformAllocation(
    val name: String,
    val key: String,
    val color: Color
)

private val platformAllocations = listOf(
    PlatformAllocation("TikTok", BudgetConfig.TIKTOK, app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.TIKTOK)),
    PlatformAllocation("Instagram", BudgetConfig.INSTAGRAM, app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.INSTAGRAM)),
    PlatformAllocation("Facebook", BudgetConfig.FACEBOOK, app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.FACEBOOK))
)

internal enum class BudgetNetworkType { CELLULAR, WIFI }

@Composable
internal fun AggregatedSocialLimitCard(
    config: BudgetConfig,
    usage: UsageSnapshot?,
    monitoredAppKeys: Set<String>,
    networkType: BudgetNetworkType?
) {
    val selectedPlatforms = platformAllocations.filter { it.key in monitoredAppKeys }
    val networkLabel = when (networkType) {
        BudgetNetworkType.CELLULAR -> "Cellular"
        BudgetNetworkType.WIFI -> "Wi-Fi"
        null -> "Network"
    }
    val totalCapMb = when (networkType) {
        BudgetNetworkType.CELLULAR -> monitoredAppKeys.sumOf(config::mobileCapFor)
        BudgetNetworkType.WIFI -> monitoredAppKeys.sumOf(config::wifiCapFor)
        null -> 0
    }
    val totalCapBytes = totalCapMb.toLong() * 1024L * 1024L
    val readings = selectedPlatforms.map { platform ->
        platform to usage?.apps?.firstOrNull { it.name == platform.name }
    }
    val platformBytes = readings.map { (_, reading) ->
        when {
            reading == null -> null
            !reading.installed -> 0L
            networkType == BudgetNetworkType.WIFI -> reading.wifiBytes
            networkType == BudgetNetworkType.CELLULAR -> reading.mobileBytes
            else -> null
        }
    }
    val usedBytes = when (networkType) {
        BudgetNetworkType.CELLULAR -> usage?.mobileBytesFor(monitoredAppKeys)
        BudgetNetworkType.WIFI -> usage?.wifiBytesFor(monitoredAppKeys)
        null -> null
    }
    val available = networkType != null && monitoredAppKeys.isNotEmpty() &&
        usedBytes != null && platformBytes.all { it != null }
    val progress = if (usedBytes != null && totalCapBytes > 0L) {
        (usedBytes.toDouble() / totalCapBytes).toFloat()
    } else null
    val remainingBytes = usedBytes?.let { totalCapBytes - it }
    val appUsageBytes = platformBytes.map { (it ?: 0L).coerceAtLeast(0L) }
    val totalAppUsage = appUsageBytes.sum()
    val representedUsage = minOf(totalAppUsage, totalCapBytes)
    var unassignedUsage = representedUsage
    val capSegments = appUsageBytes.mapIndexed { index, bytes ->
        val segment = if (index == appUsageBytes.lastIndex) {
            unassignedUsage
        } else if (totalAppUsage > 0L) {
            ((bytes.toDouble() / totalAppUsage) * representedUsage).toLong()
                .coerceAtMost(unassignedUsage)
        } else 0L
        unassignedUsage -= segment
        segment
    }
    val freeBytes = (totalCapBytes - representedUsage).coerceAtLeast(0L)

    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.SummaryCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.SummaryCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("AGGREGATED ${networkLabel.uppercase()} LIMIT", color = BudgetMuted, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.4.sp))
            UsageBadge(
                when {
                    networkType == null -> "No connection"
                    monitoredAppKeys.isEmpty() -> "No apps selected"
                    progress == null -> "Usage unavailable"
                    else -> "${(progress * 100).toInt()}% consumed"
                },
                if (progress != null && progress >= 1f) OverviewAmberTint else OverviewBlueTint,
                if (progress != null && progress >= 1f) OverviewAmber else OverviewBlue
            )
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(if (networkType == null) "—" else usedBytes?.let(::formatUsage) ?: "—", color = BudgetInk, fontSize = 29.sp, fontWeight = FontWeight.Bold, lineHeight = 33.sp)
            Text(
                when {
                    networkType == null -> "Connect to view usage"
                    monitoredAppKeys.isEmpty() -> "Enable apps in Settings"
                    else -> "of $totalCapMb MB capacity"
                },
                color = BudgetMuted,
                style = SupportingTextStyle,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    networkType == null -> "Connect to Wi-Fi or cellular to view its limit."
                    monitoredAppKeys.isEmpty() -> "Turn on an app to see its $networkLabel usage."
                    else -> "$networkLabel data across selected apps"
                },
                color = BudgetMuted,
                style = SupportingTextStyle,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            remainingBytes?.let {
                Text(
                    if (it >= 0L) "${formatUsage(it)} remaining" else "${formatUsage(-it)} over limit",
                    color = if (it >= 0L) OverviewTeal else OverviewAmber,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
        AllocationBar(
            capBytes = totalCapBytes,
            segments = capSegments,
            colors = selectedPlatforms.map { it.color },
            freeBytes = freeBytes,
            enabled = available
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            selectedPlatforms.forEachIndexed { index, platform ->
                val share = if (totalCapBytes > 0L && available) {
                    "${(capSegments[index] * 100 / totalCapBytes).toInt()}%"
                } else ""
                LegendItem(platform.name, share, platform.color)
            }
            LegendItem(
                "Remaining",
                if (totalCapBytes > 0L && available) "${(freeBytes * 100 / totalCapBytes).toInt()}%" else "",
                Track
            )
        }
    }
}

@Composable
private fun AllocationBar(capBytes: Long, segments: List<Long>, colors: List<Color>, freeBytes: Long, enabled: Boolean) {
    Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Track)) {
        if (enabled && capBytes > 0L) {
            Row(Modifier.fillMaxSize()) {
                segments.forEachIndexed { index, bytes ->
                    val fraction = bytes.toFloat() / capBytes
                    if (fraction > 0f) {
                        Box(
                            Modifier.weight(fraction).fillMaxHeight()
                                .background(colors[index])
                        )
                    }
                }
                val freeFraction = freeBytes.toFloat() / capBytes
                if (freeFraction > 0f) Spacer(Modifier.weight(freeFraction).fillMaxHeight())
            }
        }
    }
}

@Composable
private fun LegendItem(label: String, share: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(
            if (share.isBlank()) label else "$label $share",
            color = BudgetMuted,
            fontSize = 8.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun UsageBadge(text: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(text, color = foreground, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
    }
}

@Composable
internal fun MindfulConsumptionCard() {
    Row(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(OverviewBlueTint)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(Color.White), contentAlignment = Alignment.Center) {
            SettingsGlyph("information", OverviewBlue, Modifier.size(18.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Mindful Consumption", color = OverviewBlue, style = CardTitleStyle)
            Text(
                "Today's usage and saved limits are shown here to help you make mindful adjustments.",
                color = BudgetInk,
                style = SupportingTextStyle.copy(lineHeight = 14.sp)
            )
        }
    }
}

@Composable
internal fun EditBudgetsPlaceholder(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(46.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = OverviewBlue, contentColor = Color.White)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsGlyph("edit", Color.White, Modifier.size(18.dp))
            Text("Edit Budgets", style = Typography.labelLarge)
        }
    }
}

@Composable
internal fun BudgetsFooter() {
    Text(
        "Budgets are saved on this device. With monitoring on, notifications alert you as each app's cellular or Wi-Fi use approaches its limit; Unscroll does not block data use.",
        color = BudgetMuted,
        style = SupportingTextStyle.copy(lineHeight = 14.sp),
        textAlign = TextAlign.Start,
        modifier = Modifier.padding(horizontal = 2.dp)
    )
}
