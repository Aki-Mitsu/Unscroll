package app.unscroll.ui.budgets

import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.dashboard.formatUsage
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.Soft
import app.unscroll.ui.theme.Track
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.abs

internal val BudgetInk = Color(0xFF10182B)
internal val BudgetMuted = Color(0xFF5E6473)
private val BudgetBlue = Color(0xFF2563EB)
private val BudgetBlueTint = Color(0xFFE6EBFF)
private val BudgetTeal = Color(0xFF006B5F)
private val BudgetAmber = Color(0xFF9A5700)

internal fun usageProgress(usedBytes: Long, budgetMb: Int): Float =
    (usedBytes.toDouble() / (budgetMb.coerceAtLeast(1) * 1024.0 * 1024.0)).toFloat()

private fun remainingLabel(usedBytes: Long?, budgetMb: Int): String {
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
        modifier.clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(30.dp).clip(RoundedCornerShape(9.dp)).background(BudgetBlueTint), contentAlignment = Alignment.Center) {
                Text(icon, color = if (title == "Wi-Fi") BudgetTeal else BudgetBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(7.dp))
            Text(title, color = BudgetInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), maxLines = 1)
            if (progress != null) {
                Text("${(progress * 100).toInt()}%", color = BudgetBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(usedBytes?.let(::formatUsage) ?: "—", color = BudgetInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Used today", color = BudgetMuted, fontSize = 10.sp)
        if (progress != null) BudgetProgress(progress)
        Text(detail, color = BudgetMuted, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun AppBudgetCard(
    name: String,
    fallbackIcon: String,
    description: String,
    reading: MonitoredAppUsage?,
    mobileBudget: Int,
    savedCap: Int
) {
    val usedBytes = reading?.takeIf { it.installed }?.mobileBytes
    val progress = usedBytes?.let { usageProgress(it, mobileBudget) }
    val context = LocalContext.current
    val packageCandidates = when (name) {
        "TikTok" -> listOf("com.zhiliaoapp.musically", "com.zhiliaoapp.musically.go", "com.ss.android.ugc.trill")
        "Instagram" -> listOf("com.instagram.android", "com.instagram.lite")
        else -> listOf("com.facebook.katana", "com.facebook.lite")
    }
    val appIcon = remember(name) {
        packageCandidates.firstNotNullOfOrNull { packageName ->
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap().asImageBitmap() }.getOrNull()
        }
    }
    val status = when {
        progress == null -> "Usage unavailable"
        progress >= 1f -> "Limit reached"
        else -> "Within plan"
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(BudgetBlueTint), contentAlignment = Alignment.Center) {
                if (appIcon != null) Image(appIcon, contentDescription = "$name icon", modifier = Modifier.size(36.dp))
                else Text(fallbackIcon, color = BudgetBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, color = BudgetInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(description, color = BudgetMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(status, color = if (progress != null && progress >= 1f) BudgetAmber else BudgetTeal, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(if (progress == null) "—" else "${(progress * 100).toInt()}%", color = BudgetInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
        BudgetProgress(progress)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${if (reading?.installed == false) "—" else usedBytes?.let(::formatUsage) ?: "—"} / ${mobileBudget} MB",
                color = BudgetInk, fontSize = 11.sp, fontWeight = FontWeight.Medium
            )
            Text(remainingLabel(usedBytes, mobileBudget), color = BudgetMuted, fontSize = 10.sp, fontWeight = FontWeight.Medium)
        }
        Text("Daily mobile budget: $savedCap MB", color = BudgetMuted, fontSize = 10.sp)
    }
}

@Composable
internal fun RefreshUsageAction(refreshing: Boolean, onClick: () -> Unit) {
    val actionColor = if (refreshing) BudgetMuted else BudgetBlue
    Row(
        Modifier.clip(CircleShape)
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
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RefreshUsageGlyph(color: Color) {
    Canvas(Modifier.size(16.dp)) {
        val stroke = 1.7.dp.toPx()
        drawArc(
            color,
            startAngle = 45f,
            sweepAngle = 275f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * .83f, size.height * .18f),
            androidx.compose.ui.geometry.Offset(size.width * .83f, size.height * .43f),
            stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * .83f, size.height * .18f),
            androidx.compose.ui.geometry.Offset(size.width * .61f, size.height * .21f),
            stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
internal fun UsageUnavailableCard(message: String, onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BudgetBlueTint)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(message, color = BudgetInk, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = onOpenSettings) { Text("Settings", color = BudgetBlue, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
internal fun StudyZonePreferenceCard(enabled: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("Study Zone preference", color = BudgetInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("Existing optional Wi-Fi setting; separate from mobile totals.", color = BudgetMuted, fontSize = 11.sp)
        }
        Switch(checked = enabled, onCheckedChange = { onToggle() })
    }
}

@Composable
private fun BudgetProgress(progress: Float?) {
    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Track)) {
        if (progress != null) {
            Box(
                Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(6.dp).clip(CircleShape)
                    .background(if (progress >= 1f) BudgetAmber else BudgetBlue)
            )
        }
    }
}
