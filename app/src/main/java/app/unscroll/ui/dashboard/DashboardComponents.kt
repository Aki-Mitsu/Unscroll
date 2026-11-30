package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.*
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.NumericFamily
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.data.network.UsageSnapshot
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DashboardBlue = Color(0xFF2563EB)
private val DashboardBlueTint = Color(0xFFE0E7FF)
private val DashboardMintTint = Color(0xFFD4F7F1)

@Composable
internal fun NetworkBudgets(config: BudgetConfig, snapshot: UsageSnapshot?, monitoredAppKeys: Set<String>) {
    val mobileBytes = snapshot?.mobileBytesFor(monitoredAppKeys)
    val wifiBytes = snapshot?.wifiBytesFor(monitoredAppKeys)
    val mobileCap = monitoredAppKeys.sumOf(config::mobileCapFor)
    val wifiCap = monitoredAppKeys.sumOf(config::wifiCapFor)
    val mobileCapBytes = mobileCap * 1024L * 1024L
    val mobileProgress = mobileBytes?.takeIf { mobileCap > 0 }?.let {
        (it.toDouble() / mobileCapBytes).toFloat()
    }
    val mobileRemaining = mobileBytes?.let { used ->
        val remaining = (mobileCapBytes - used).coerceAtLeast(0L)
        val exceeded = (used - mobileCapBytes).coerceAtLeast(0L)
        if (exceeded > 0L) "0 MB remaining · ${formatUsage(exceeded)} over"
        else "${formatUsage(remaining)} remaining"
    }
    val wifiRemaining = wifiBytes?.let { used ->
        val remainingBytes = wifiCap.toLong() * 1024L * 1024L - used
        if (remainingBytes >= 0L) "${formatUsage(remainingBytes)} remaining"
        else "0 MB remaining · ${formatUsage(-remainingBytes)} over"
    } ?: "Usage unavailable"

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BudgetCard(
            title = "Mobile Data",
            amount = mobileBytes?.let(::formatUsage) ?: "—",
            detail = mobileRemaining ?: if (monitoredAppKeys.isEmpty()) "No apps selected" else "$mobileCap MB daily mobile budget",
            progress = mobileProgress,
            icon = "cellular",
            accent = DashboardBlue,
            iconBackground = DashboardBlueTint,
            modifier = Modifier.weight(1f)
        )
        BudgetCard(
            title = "Wi-Fi Data",
            amount = wifiBytes?.let(::formatUsage) ?: "—",
            detail = "$wifiRemaining · Wi-Fi budget $wifiCap MB",
            progress = wifiBytes?.let { (it.toDouble() / (wifiCap * 1024.0 * 1024.0)).toFloat() },
            icon = "wifi",
            accent = Teal,
            iconBackground = DashboardMintTint,
            modifier = Modifier.weight(1f)
        )
    }
}



@Composable
private fun BudgetCard(
    title: String,
    amount: String,
    detail: String,
    progress: Float?,
    icon: String,
    accent: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.clip(UnscrollDimensions.StandardCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(iconBackground), contentAlignment = Alignment.Center) {
                SettingsGlyph(icon, accent, Modifier.size(minOf(18.dp, UnscrollDimensions.StandardIconSize)))
            }
            Text(
                progress?.let { "${(it * 100).toInt()}%" } ?: "Usage only",
                color = if (progress != null) accent else Muted,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium)
            )
        }
        Text(title, color = Muted, style = SupportingTextStyle)
        Text(
            amount,
            color = Ink,
            fontFamily = NumericFamily,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(detail, color = Muted, style = SmallLabelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (progress != null) ProgressTrack(progress, accent = accent, height = 6.dp)
    }
}

@Composable
private fun ProgressTrack(progress: Float, accent: Color, height: androidx.compose.ui.unit.Dp = 6.dp) {
    Box(Modifier.fillMaxWidth().height(height).clip(CircleShape).background(DashboardBlueTint)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(height).clip(CircleShape).background(accent))
    }
}

@Composable
internal fun ImpactGlyph() {
    Canvas(Modifier.size(17.dp)) {
        drawCircle(DashboardBlue, radius = size.minDimension * 0.43f, style = Stroke(1.5.dp.toPx()))
        drawArc(DashboardBlue, -55f, 230f, false, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
        drawCircle(DashboardBlue, radius = 1.5.dp.toPx(), center = Offset(size.width * 0.5f, size.height * 0.5f))
    }
}

@Composable
internal fun ClockGlyph() {
    Canvas(Modifier.size(11.dp)) {
        val stroke = 1.dp.toPx()
        drawCircle(Muted, radius = size.minDimension * 0.42f, style = Stroke(stroke))
        drawLine(Muted, Offset(size.width * 0.5f, size.height * 0.25f), Offset(size.width * 0.5f, size.height * 0.52f), stroke, cap = StrokeCap.Round)
        drawLine(Muted, Offset(size.width * 0.5f, size.height * 0.5f), Offset(size.width * 0.68f, size.height * 0.62f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
internal fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card)
            .drawBehind { drawLine(Outline, Offset(0f, 0f), Offset(size.width, 0f), 0.5.dp.toPx()) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        listOf("Home", "Budgets", "Settings").forEachIndexed { index, label ->
            val active = selected == index
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .clickable(onClickLabel = "Open $label") { onSelect(index) }
                    .padding(vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    Modifier.size(width = 54.dp, height = 32.dp).clip(CircleShape)
                        .background(if (active) Color(0xFFDBEAFE) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    NavigationGlyph(index, if (active) Color(0xFF2563EB) else Muted)
                }
                Text(
                    label,
                    color = if (active) Color(0xFF2563EB) else Ink,
                    fontSize = 11.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun NavigationGlyph(index: Int, color: Color) {
    val name = when (index) {
        0 -> "home"
        1 -> "budget"
        else -> "settings"
    }
    SettingsGlyph(name, color, Modifier.size(UnscrollDimensions.StandardIconSize))
}
