package app.unscroll.ui.dashboard

import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsAppMark
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.PrimaryText
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.SectionHeadingStyle
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle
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
internal fun HomeHeader() {
    Row(
        Modifier.fillMaxWidth().background(Card).padding(
            horizontal = UnscrollDimensions.HeaderHorizontalPadding,
            vertical = UnscrollDimensions.HeaderVerticalPadding
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.fillMaxWidth(),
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
    }
}



@Composable
internal fun HomeDashboardContent(
    modifier: Modifier = Modifier,
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionCounting: Boolean,
    sessionMinutes: Int,
    monitoringStatus: String,
    onToggleMonitoring: () -> Unit,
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
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(UnscrollDimensions.SectionSpacing)
    ) {
        DashboardHeroSection(
            monitoring, monitoringStatus, hasUsageAccess, onToggleMonitoring, onOpenSettings
        )
        DoomscrollImpactCard(usageSnapshot, monitoredAppKeys, monitoring, sessionActive, sessionCounting, sessionMinutes)
        NetworkBudgets(budgetConfig, usageSnapshot, monitoredAppKeys)
        MonitoredApps(
            config = budgetConfig,
            snapshot = usageSnapshot,
            monitoredAppKeys = monitoredAppKeys,
            filter = selectedFilter,
            onFilter = onFilter,
            onOpenSettings = onOpenSettings,
            onManageAll = onOpenBudgets,
            refreshingUsage = refreshingUsage,
            onRefreshUsage = onRefreshUsage
        )
    }
}
