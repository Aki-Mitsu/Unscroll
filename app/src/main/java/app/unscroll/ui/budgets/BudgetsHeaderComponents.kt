package app.unscroll.ui.budgets

import app.unscroll.ui.dashboard.BellIcon
import app.unscroll.ui.theme.Card
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HeaderBlue = Color(0xFF2563EB)
private val HeaderBlueTint = Color(0xFFE6EBFF)
private val HeaderTeal = Color(0xFF006B5F)

@Composable
internal fun BudgetsHeader(onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card).padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(HeaderBlue),
                contentAlignment = Alignment.Center
            ) { Text("⌛", color = Color.White, fontSize = 19.sp) }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("UNSCROLL", color = HeaderTeal, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
                Text("Budgets Overview", color = BudgetInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            HeaderAction("Open notification preferences", onOpenSettings) { BellIcon(BudgetInk) }
            HeaderAction("Open Settings", onOpenSettings) { ProfileGlyph() }
        }
    }
}

@Composable
private fun HeaderAction(label: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(CircleShape).background(HeaderBlueTint)
            .clickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { icon() }
}

@Composable
private fun ProfileGlyph() {
    Canvas(Modifier.size(18.dp)) {
        val stroke = 1.6.dp.toPx()
        drawCircle(BudgetInk, size.minDimension * 0.16f, center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.3f), style = Stroke(stroke))
        drawArc(
            BudgetInk, 205f, 130f, false,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.4f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.5f),
            style = Stroke(stroke, cap = StrokeCap.Round)
        )
    }
}

@Composable
internal fun MonitoringStatusBanner(enabled: Boolean, status: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Surface(
            color = if (enabled) Color(0xFFDDF7F0) else HeaderBlueTint,
            shape = CircleShape
        ) {
            Row(
                Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier.size(7.dp).clip(CircleShape)
                        .background(if (enabled) HeaderTeal else HeaderBlue)
                )
                Text(
                    if (enabled) "ACTIVE MONITORING" else "MONITORING PAUSED",
                    color = if (enabled) HeaderTeal else HeaderBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.3.sp
                )
            }
        }
        if (status.isNotBlank()) {
            Text(status, color = BudgetMuted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
