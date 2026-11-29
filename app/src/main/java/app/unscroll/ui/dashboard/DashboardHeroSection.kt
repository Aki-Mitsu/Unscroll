package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle
import app.unscroll.ui.theme.SurfaceContainerLow
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.UnscrollDimensions
import app.unscroll.ui.settings.SettingsGlyph
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun DashboardHeroSection(
    monitoring: Boolean,
    monitoringStatus: String,
    hasUsageAccess: Boolean,
    onToggleMonitoring: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val statusDetail = monitoringStatus.takeIf {
        it.isNotBlank() &&
            it != "Monitoring is active." &&
            it != "Monitoring is stopped." &&
            !it.contains("no monitored app", ignoreCase = true)
    }
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.SummaryCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.SummaryCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(HomeBlueTint),
                    contentAlignment = Alignment.Center
                ) { BreathingPlantGlyph() }
                Text(
                    "Unscroll",
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            WifiNetworkLabel(paused = false, showNetworkPrefix = true)
        }
        Text(
            "Uses network activity as a general signal of app use, not exact screen time.",
            color = Muted,
            style = SupportingTextStyle.copy(lineHeight = 13.sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Surface(
            modifier = Modifier.clip(CircleShape)
                .clickable(
                    onClickLabel = if (monitoring) "Pause monitoring" else "Resume monitoring",
                    onClick = onToggleMonitoring
                ),
            color = if (monitoring) HomeMintTint else SurfaceContainerLow,
            shape = CircleShape,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (monitoring) Teal.copy(alpha = 0.28f) else Outline.copy(alpha = 0.65f)
            )
        ) {
            Row(
                Modifier.padding(start = 11.dp, end = 7.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    Modifier.size(8.dp).clip(CircleShape)
                        .background(if (monitoring) Teal else Muted)
                )
                Text(
                    if (monitoring) "Active" else "Paused",
                    color = if (monitoring) Teal else Muted,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
                )
                Surface(
                    color = Color.White.copy(alpha = 0.65f),
                    shape = CircleShape
                ) {
                    Row(
                        Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (monitoring) "Pause" else "Resume",
                            color = if (monitoring) Teal else Ink,
                            style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold)
                        )
                        MonitoringChevron(color = if (monitoring) Teal else Ink)
                    }
                }
            }
        }

        if (!hasUsageAccess) {
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
                    .clickable(onClick = onOpenSettings),
                color = HomeAmberTint,
                shape = RoundedCornerShape(11.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccessWarningIcon()
                    Text(
                        "Usage Access is needed to read app usage.",
                        modifier = Modifier.weight(1f),
                        color = HomeAmber,
                        style = SupportingTextStyle.copy(lineHeight = 13.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("Set up", color = HomeBlue, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        } else if (statusDetail != null) {
            Text(
                statusDetail,
                color = Muted,
                style = SmallLabelStyle.copy(lineHeight = 12.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MonitoringChevron(color: Color) {
    SettingsGlyph("expand", color, Modifier.size(10.dp))
}

@Composable
private fun AccessWarningIcon() {
    SettingsGlyph("warning", HomeAmber, Modifier.size(14.dp))
}