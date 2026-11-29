package app.unscroll.ui.budgets

import app.unscroll.ui.dashboard.BellIcon
import app.unscroll.ui.settings.SettingsAppMark
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.UnscrollDimensions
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

private val HeaderBlue = PrimaryActionBlue
private val HeaderBlueTint = Color(0xFFE6EBFF)
private val HeaderTeal = Teal

@Composable
internal fun BudgetsHeader(onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Card).padding(
            horizontal = UnscrollDimensions.HeaderHorizontalPadding,
            vertical = UnscrollDimensions.HeaderVerticalPadding
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing)
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing)
        ) {
            SettingsAppMark(UnscrollDimensions.HeaderBrandMarkSize)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    "UNSCROLL",
                    color = HeaderTeal,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                )
                Text(
                    "Budgets Overview",
                    color = BudgetInk,
                    style = AppBarTitleStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing)
        ) {
            HeaderAction("Open notification preferences", onOpenSettings, highlighted = false) {
                BellIcon(BudgetInk)
            }
            HeaderAction("Open Settings", onOpenSettings, highlighted = true) {
                ProfileGlyph(Color.White)
            }
        }
    }
}

@Composable
private fun HeaderAction(
    label: String,
    onClick: () -> Unit,
    highlighted: Boolean,
    icon: @Composable () -> Unit
) {
    Box(
        Modifier.size(UnscrollDimensions.HeaderActionSize).clip(CircleShape)
            .background(if (highlighted) HeaderBlue else Color.Transparent)
            .clickable(onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
    ) { icon() }
}

@Composable
private fun ProfileGlyph(color: Color) {
    Canvas(Modifier.size(UnscrollDimensions.HeaderIconSize)) {
        val stroke = 1.6.dp.toPx()
        drawCircle(color, size.minDimension * 0.16f, center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.3f), style = Stroke(stroke))
        drawArc(
            color, 205f, 130f, false,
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
