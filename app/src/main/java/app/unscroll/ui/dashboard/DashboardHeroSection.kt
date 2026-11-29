package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.SurfaceContainerLow
import app.unscroll.ui.theme.Teal
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Card)
            .border(1.dp, Outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp)).padding(16.dp),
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
            fontSize = 10.sp,
            lineHeight = 13.sp,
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
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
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
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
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
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("Set up", color = HomeBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        } else if (statusDetail != null) {
            Text(
                statusDetail,
                color = Muted,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MonitoringChevron(color: Color) {
    Canvas(Modifier.size(10.dp)) {
        val stroke = 1.4.dp.toPx()
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .38f),
            androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .66f),
            stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .66f),
            androidx.compose.ui.geometry.Offset(size.width * .8f, size.height * .38f),
            stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun AccessWarningIcon() {
    Canvas(Modifier.size(14.dp)) {
        val stroke = 1.4.dp.toPx()
        val triangle = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * .5f, size.height * .08f)
            lineTo(size.width * .92f, size.height * .88f)
            lineTo(size.width * .08f, size.height * .88f)
            close()
        }
        drawPath(triangle, HomeAmber, style = Stroke(stroke, cap = StrokeCap.Round))
        drawLine(
            HomeAmber,
            androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .34f),
            androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .59f),
            stroke,
            cap = StrokeCap.Round
        )
        drawCircle(
            HomeAmber,
            radius = stroke * .75f,
            center = androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .73f)
        )
    }
}