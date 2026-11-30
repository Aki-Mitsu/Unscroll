package app.unscroll.ui.budgets

import app.unscroll.ui.settings.SettingsAppMark
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HeaderBlue = PrimaryActionBlue
private val HeaderBlueTint = app.unscroll.ui.dashboard.HomeBlueTint
private val HeaderTeal = Teal

@Composable
internal fun BudgetsHeader() {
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
    }
}



@Composable
internal fun MonitoringStatusBanner(enabled: Boolean) {
    Surface(
            color = if (enabled) app.unscroll.ui.dashboard.HomeMintTint else HeaderBlueTint,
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
}
