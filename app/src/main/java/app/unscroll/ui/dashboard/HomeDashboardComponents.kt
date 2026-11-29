package app.unscroll.ui.dashboard

import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsAppMark
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryText
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val HomeBlue = Color(0xFF2563EB)
internal val HomeBlueTint = Color(0xFFE5EAFE)
internal val HomeMintTint = Color(0xFFD9F7F1)
internal val HomeAmberTint = Color(0xFFFFEEDB)
internal val HomeAmber = Color(0xFFB45309)

@Composable
internal fun HomeHeader(onOpenSettings: () -> Unit) {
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
                    color = Teal,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp)
                )
                Text(
                    "Main Dashboard",
                    color = PrimaryText,
                    style = AppBarTitleStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Surface(
            modifier = Modifier.size(UnscrollDimensions.HeaderActionSize)
                .clip(CircleShape).clickable(onClick = onOpenSettings),
            color = PrimaryActionBlue,
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) { ProfileSettingsGlyph() }
        }
    }
}

@Composable
private fun ProfileSettingsGlyph() {
    Canvas(Modifier.size(UnscrollDimensions.HeaderIconSize)) {
        val sw = 1.7.dp.toPx()
        drawCircle(Color.White, radius = size.width * 0.16f, center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.32f), style = Stroke(sw))
        drawArc(
            Color.White, 205f, 130f, false,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.42f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.64f, size.height * 0.48f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
    }
}

@Composable
internal fun HomeDashboardContent(
    modifier: Modifier = Modifier,
    monitoring: Boolean,
    monitoringStatus: String,
    onToggleMonitoring: () -> Unit,
    sessionMinutes: Int,
    sessionActive: Boolean,
    usageMessage: String,
    refreshingUsage: Boolean,
    onRefreshUsage: () -> Unit,
    hasUsageAccess: Boolean,
    onOpenSettings: () -> Unit,
    onOpenBudgets: () -> Unit,
    budgetConfig: BudgetConfig,
    monitoredAppKeys: Set<String>,
    usageSnapshot: UsageSnapshot?,
    selectedFilter: Int,
    onFilter: (Int) -> Unit,
    onTakeBreak: () -> Unit
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DashboardHeroSection(
            monitoring, monitoringStatus, hasUsageAccess, onToggleMonitoring, onOpenSettings
        )
        EstimatedScrollingCard(sessionMinutes, sessionActive)
        NetworkBudgets(budgetConfig, usageSnapshot, monitoredAppKeys)
        MonitoredApps(
            config = budgetConfig,
            snapshot = usageSnapshot,
            monitoredAppKeys = monitoredAppKeys,
            filter = selectedFilter,
            onFilter = onFilter,
            onOpenSettings = onOpenSettings,
            onManageAll = onOpenBudgets,
            usageMessage = usageMessage,
            refreshingUsage = refreshingUsage,
            onRefreshUsage = onRefreshUsage
        )
        BreatherCard(onTakeBreak)
    }
}

@Composable
internal fun BreathingPlantGlyph() {
    Canvas(Modifier.size(32.dp)) {
        val stem = 1.7.dp.toPx()
        val centerX = size.width * 0.5f
        drawLine(Teal, androidx.compose.ui.geometry.Offset(centerX, size.height * 0.82f), androidx.compose.ui.geometry.Offset(centerX, size.height * 0.32f), stem, cap = StrokeCap.Round)
        drawOval(Teal, topLeft = androidx.compose.ui.geometry.Offset(centerX - size.width * 0.28f, size.height * 0.19f), size = androidx.compose.ui.geometry.Size(size.width * 0.27f, size.height * 0.19f))
        drawOval(HomeBlue, topLeft = androidx.compose.ui.geometry.Offset(centerX + size.width * 0.02f, size.height * 0.38f), size = androidx.compose.ui.geometry.Size(size.width * 0.27f, size.height * 0.19f))
    }
}

@Composable
private fun EstimatedScrollingCard(sessionMinutes: Int, sessionActive: Boolean) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.5f), RoundedCornerShape(18.dp)).padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ImpactGlyph()
                Text("Doomscroll Impact", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            HomePill("Daily threshold N/A", HomeAmberTint, HomeAmber)
        }
        Box(Modifier.size(154.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(144.dp)) {
                val stroke = 13.dp.toPx()
                drawArc(HomeBlueTint, -90f, 360f, false, style = Stroke(width = stroke, cap = StrokeCap.Round))
                // The arcs are a static visual treatment; no scrolling-time progress is available.
                drawArc(HomeAmber, -90f, 76f, false, style = Stroke(width = stroke, cap = StrokeCap.Round))
                drawArc(HomeBlue, 2f, 130f, false, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "PASSIVE FLOW",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
                Text(
                    "N/A",
                    modifier = Modifier.semantics { contentDescription = "Scrolling-time estimate unavailable" },
                    color = Ink,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 40.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    ClockGlyph()
                    Text("Today", color = Muted, fontSize = 10.sp)
                }
            }
        }
        Text("Estimated Scrolling Time", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "A daily estimate is not available yet.",
            color = Muted,
            fontSize = 11.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (sessionActive) {
            Surface(color = HomeAmberTint, shape = CircleShape) {
                Text(
                    "Network-confirmed session · $sessionMinutes active min",
                    color = HomeAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun HomePill(text: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(text, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
    }
}

@Composable
private fun BreatherCard(onTakeBreak: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(HomeBlueTint).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(HomeMintTint), contentAlignment = Alignment.Center) {
            BreathingPlantGlyph()
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Take a 5-minute breather", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("Pause, breathe, then return with intention.", color = Muted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick = onTakeBreak,
            shape = RoundedCornerShape(9.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 9.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HomeBlue, contentColor = OnPrimary)
        ) { Text("Start", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
    }
}
