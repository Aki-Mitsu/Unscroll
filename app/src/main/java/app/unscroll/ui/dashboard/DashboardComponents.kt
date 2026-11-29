package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.*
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

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BudgetCard(
            title = "Mobile Data",
            amount = mobileBytes?.let(::formatUsage) ?: "—",
            detail = mobileRemaining ?: if (monitoredAppKeys.isEmpty()) "No apps selected" else "$mobileCap MB daily mobile budget",
            networkLabel = if (monitoredAppKeys.isEmpty()) "Select apps in Settings" else "Combined active app budgets: $mobileCap MB/day",
            progress = mobileProgress,
            icon = "▥",
            accent = DashboardBlue,
            iconBackground = DashboardBlueTint,
            modifier = Modifier.weight(1f)
        )
        BudgetCard(
            title = "Wi-Fi Data",
            amount = wifiBytes?.let(::formatUsage) ?: "—",
            detail = "No Wi-Fi budget",
            networkLabel = "Today's Wi-Fi total",
            progress = null,
            icon = "wifi",
            accent = Teal,
            iconBackground = DashboardMintTint,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
internal fun WifiIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(18.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        val outerArc = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.12f, size.height * 0.42f)
            quadraticTo(
                size.width * 0.5f, size.height * 0.07f,
                size.width * 0.88f, size.height * 0.42f
            )
        }
        val innerArc = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.29f, size.height * 0.62f)
            quadraticTo(
                size.width * 0.5f, size.height * 0.43f,
                size.width * 0.71f, size.height * 0.62f
            )
        }
        drawPath(outerArc, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawPath(innerArc, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
        drawCircle(
            color,
            radius = 1.5.dp.toPx(),
            center = Offset(size.width * 0.5f, size.height * 0.78f)
        )
    }
}

@Composable
private fun BudgetCard(
    title: String,
    amount: String,
    detail: String,
    networkLabel: String,
    progress: Float?,
    icon: String,
    accent: Color,
    iconBackground: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)).background(iconBackground), contentAlignment = Alignment.Center) {
                if (icon == "wifi") WifiIcon(accent) else Text(icon, color = accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                progress?.let { "${(it * 100).toInt()}% cap" } ?: "Usage only",
                color = if (progress != null) accent else Muted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Text(title, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Text(
            amount,
            color = Ink,
            fontFamily = NumericFamily,
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(detail, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (progress != null) ProgressTrack(progress, accent = accent, height = 6.dp)
        Text(networkLabel, color = Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    Canvas(Modifier.size(21.dp)) {
        val stroke = 1.8.dp.toPx()
        when (index) {
            0 -> {
                val gap = size.width * 0.12f
                val tile = (size.width - gap) / 2f
                drawRoundRect(color, Offset(0f, 0f), androidx.compose.ui.geometry.Size(tile, tile), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                drawRoundRect(color, Offset(tile + gap, 0f), androidx.compose.ui.geometry.Size(tile, tile), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                drawRoundRect(color, Offset(0f, tile + gap), androidx.compose.ui.geometry.Size(tile, tile), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
                drawRoundRect(color, Offset(tile + gap, tile + gap), androidx.compose.ui.geometry.Size(tile, tile), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()))
            }
            1 -> {
                drawCircle(color, radius = size.minDimension * 0.38f, style = Stroke(stroke))
                drawLine(color, Offset(size.width * 0.5f, size.height * 0.5f), Offset(size.width * 0.5f, size.height * 0.25f), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.5f, size.height * 0.5f), Offset(size.width * 0.68f, size.height * 0.58f), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(size.width * 0.36f, size.height * 0.06f), Offset(size.width * 0.64f, size.height * 0.06f), stroke, cap = StrokeCap.Round)
            }
            else -> {
                listOf(0.22f, 0.5f, 0.78f).forEachIndexed { i, y ->
                    drawLine(color, Offset(size.width * 0.08f, size.height * y), Offset(size.width * 0.92f, size.height * y), stroke, cap = StrokeCap.Round)
                    val knobX = listOf(0.36f, 0.7f, 0.48f)[i]
                    drawCircle(color, radius = stroke * 1.5f, center = Offset(size.width * knobX, size.height * y))
                }
            }
        }
    }
}
