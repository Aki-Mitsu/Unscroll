package app.unscroll.ui.budgets

import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.dashboard.formatUsage
import app.unscroll.ui.settings.SettingsAppGlyph
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.Soft
import app.unscroll.ui.theme.SupportingTextStyle
import app.unscroll.ui.theme.Track
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

internal val BudgetInk = app.unscroll.ui.theme.Ink
internal val BudgetMuted = app.unscroll.ui.theme.Muted
private val BudgetBlue = app.unscroll.ui.theme.PrimaryActionBlue
private val BudgetBlueTint = app.unscroll.ui.dashboard.HomeBlueTint
private val BudgetMintTint = app.unscroll.ui.dashboard.HomeMintTint
private val BudgetTeal = app.unscroll.ui.theme.Teal
private val BudgetAmber = app.unscroll.ui.dashboard.HomeAmber

internal fun usageProgress(usedBytes: Long, budgetMb: Int): Float =
    (usedBytes.toDouble() / (budgetMb.coerceAtLeast(1) * 1024.0 * 1024.0)).toFloat()

internal fun budgetRemainingLabel(usedBytes: Long?, budgetMb: Int): String {
    if (usedBytes == null) return "Usage unavailable"
    val difference = budgetMb * 1024L * 1024L - usedBytes
    return if (difference >= 0L) "${formatUsage(difference)} remaining"
    else "0 MB remaining · ${formatUsage(abs(difference))} over allocation"
}

@Composable
internal fun NetworkUsageCard(
    title: String,
    icon: String,
    usedBytes: Long?,
    detail: String,
    progress: Float?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.clip(UnscrollDimensions.StandardCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(if (icon == "wifi") BudgetMintTint else BudgetBlueTint), contentAlignment = Alignment.Center) {
                SettingsGlyph(icon, if (icon == "wifi") BudgetTeal else BudgetBlue, Modifier.size(18.dp))
            }
            Spacer(Modifier.width(7.dp))
            Text(title, color = BudgetInk, style = CardTitleStyle, modifier = Modifier.weight(1f), maxLines = 1)
            if (progress != null) {
                Text("${(progress * 100).toInt()}%", color = BudgetBlue, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
            }
        }
        Text(usedBytes?.let(::formatUsage) ?: "—", color = BudgetInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Used today", color = BudgetMuted, style = SmallLabelStyle)
        if (progress != null) BudgetProgress(progress)
        Text(detail, color = BudgetMuted, style = SmallLabelStyle.copy(lineHeight = 13.sp), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun AppBudgetCard(
    name: String,
    appKey: String,
    description: String,
    reading: MonitoredAppUsage?,
    networkType: BudgetNetworkType?,
    mobileBudget: Int,
    wifiBudget: Int,
    savedCap: Int
) {
    val appReading = reading?.takeIf { it.installed }
    val usedBytes = when (networkType) {
        BudgetNetworkType.CELLULAR -> appReading?.mobileBytes
        BudgetNetworkType.WIFI -> appReading?.wifiBytes
        null -> null
    }
    val appAccent = app.unscroll.ui.dashboard.monitoredAppAccent(appKey)
    val activeBudget = when (networkType) {
        BudgetNetworkType.CELLULAR -> mobileBudget
        BudgetNetworkType.WIFI -> wifiBudget
        null -> 0
    }
    val progress = usedBytes?.let { usageProgress(it, activeBudget) }
    val status = when {
        networkType == null -> "No connection"
        progress == null -> "Usage unavailable"
        progress >= 1f -> "Limit reached"
        else -> "Within plan"
    }
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(appAccent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                SettingsAppGlyph(name, appKey, appAccent, Modifier.size(34.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, color = BudgetInk, style = CardTitleStyle)
                Text(description, color = BudgetMuted, style = SmallLabelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(status, color = if (networkType == BudgetNetworkType.CELLULAR && progress != null && progress >= 1f) BudgetAmber else appAccent, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
            Text(progress?.let { "${(it * 100).toInt()}%" } ?: "—", color = BudgetInk, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
        }
        BudgetProgress(progress, accent = appAccent)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (networkType == null) "—" else "${usedBytes?.let(::formatUsage) ?: "—"} / $activeBudget MB",
                color = BudgetInk, style = SupportingTextStyle.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                if (networkType == null) "Connect to a network" else budgetRemainingLabel(usedBytes, activeBudget),
                color = BudgetMuted, style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium)
            )
        }
        Text(
            when (networkType) {
                BudgetNetworkType.CELLULAR -> "Daily cellular budget: $savedCap MB"
                BudgetNetworkType.WIFI -> "Daily Wi-Fi budget: $wifiBudget MB"
                null -> "Usage appears when connected to Wi-Fi or cellular."
            },
            color = BudgetMuted,
            style = SmallLabelStyle
        )
    }
}

@Composable
internal fun RefreshUsageAction(refreshing: Boolean, onClick: () -> Unit) {
    val actionColor = if (refreshing) BudgetMuted else BudgetBlue
    Row(
        Modifier.height(UnscrollDimensions.PrimaryButtonHeight).clip(CircleShape)
            .background(BudgetBlueTint)
            .border(1.dp, Outline.copy(alpha = 0.5f), CircleShape)
            .clickable(
                enabled = !refreshing,
                onClickLabel = if (refreshing) "Updating usage" else "Refresh usage",
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        RefreshUsageGlyph(actionColor)
        Text(
            if (refreshing) "Updating…" else "Refresh",
            color = actionColor,
            style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
private fun RefreshUsageGlyph(color: Color) {
    SettingsGlyph("refresh", color, Modifier.size(16.dp))
}

@Composable
internal fun UsageUnavailableCard(message: String, onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(BudgetBlueTint)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(message, color = BudgetInk, style = SupportingTextStyle.copy(lineHeight = 15.sp), modifier = Modifier.weight(1f))
        TextButton(
            onClick = onOpenSettings,
            modifier = Modifier.height(UnscrollDimensions.PrimaryButtonHeight)
        ) { Text("Settings", color = BudgetBlue, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
internal fun StudyZonePreferenceCard(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Study Zone preference", color = BudgetInk, style = CardTitleStyle)
            Text("Existing optional Wi-Fi setting; separate from mobile totals.", color = BudgetMuted, style = SupportingTextStyle)
        }
        Switch(
            checked = enabled,
            onCheckedChange = { onToggle() },
            modifier = Modifier.size(width = 42.dp, height = 30.dp),
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = app.unscroll.ui.theme.PrimaryActionBlue,
                checkedBorderColor = app.unscroll.ui.theme.PrimaryActionBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = app.unscroll.ui.theme.SurfaceContainerLow,
                uncheckedBorderColor = app.unscroll.ui.theme.OutlineStrong
            )
        )
    }
}

@Composable
private fun BudgetProgress(progress: Float?, accent: Color = BudgetBlue) {
    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Track)) {
        if (progress != null) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp).clip(CircleShape)
                    .background(if (progress >= 1f) BudgetAmber else accent)
            )
        }
    }
}
