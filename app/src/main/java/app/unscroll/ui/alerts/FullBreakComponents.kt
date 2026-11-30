package app.unscroll.ui.alerts

import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal val BreakBlue = PrimaryActionBlue
internal val BreakBlueTint = PrimaryActionBlueTint
internal val InterventionMetricLabelStyle = SmallLabelStyle.copy(
    fontSize = 10.sp,
    lineHeight = 14.sp,
    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
)
internal val InterventionIdentitySubtitleStyle = SmallLabelStyle.copy(fontSize = 10.sp, lineHeight = 14.sp)
internal val InterventionMetricValueStyle = CardTitleStyle.copy(
    fontSize = 14.sp,
    lineHeight = 18.sp,
    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
)
internal val InterventionMetricDetailStyle = SmallLabelStyle.copy(fontSize = 9.sp, lineHeight = 12.sp)
internal val InterventionPrimaryButtonTextStyle = CardTitleStyle.copy(
    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
)
internal val InterventionSecondaryButtonTextStyle = BodyTextStyle.copy(
    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
)
internal val BreakTeal = Color(0xFF078B82)
internal val BreakTealTint = Color(0xFFD8F8F4)
internal val BreakNavy = Color(0xFF20283B)
internal val BreakLine = Color(0xFFE8EAF5)

@Composable
internal fun BreakHeader(testPreview: Boolean, guidedDemo: Boolean, onDismiss: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = BreakTealTint, shape = CircleShape) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                BellMark()
                Text(
                    when {
                        guidedDemo -> "Guided Demo · Full Break"
                        testPreview -> "Test Preview · 35 min"
                        else -> "Android Break Reminder"
                    },
                    color = BreakTeal,
                    fontSize = 11.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                )
            }
        }
        Box(Modifier.weight(1f))
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(BreakBlueTint).clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Text("×", color = BreakNavy, fontSize = 23.sp, lineHeight = 24.sp)
        }
    }
}

@Composable
internal fun BreakIllustration() {
    val transition = rememberInfiniteTransition(label = "break-breath")
    val breathProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing-ring-scale"
    )
    val ringScale = .93f + breathProgress * .12f
    val centerScale = .82f + breathProgress * .36f

    Box(Modifier.size(178.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(178.dp)) {
            val unit = size.minDimension
            drawCircle(Color(0xFFB8F4EF).copy(alpha = .14f), radius = unit * .46f * ringScale)
            drawCircle(Color(0xFFD8DBFF).copy(alpha = .25f), radius = unit * .40f * ringScale)
            drawCircle(Color(0xFFE5E8FF), radius = unit * .34f * ringScale)
            drawCircle(BreakTealTint, radius = unit * .26f * ringScale)
            drawCircle(BreakBlue, radius = unit * .18f * centerScale)
            drawCircle(Color.White, radius = unit * .012f * centerScale)
        }
    }
}

@Composable
internal fun BellMark() {
    Canvas(Modifier.size(15.dp)) {
        val strokeWidth = 1.7.dp.toPx()
        drawArc(
            color = BreakTeal,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .16f),
            size = androidx.compose.ui.geometry.Size(size.width * .6f, size.height * .68f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            BreakTeal,
            androidx.compose.ui.geometry.Offset(size.width * .17f, size.height * .78f),
            androidx.compose.ui.geometry.Offset(size.width * .83f, size.height * .78f),
            strokeWidth
        )
        drawCircle(
            BreakTeal,
            radius = strokeWidth * .75f,
            center = androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .9f)
        )
    }
}

@Composable
internal fun AppMark() {
    Box(
        Modifier.size(UnscrollDimensions.IconContainerSize)
            .clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius))
            .background(BreakNavy),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, BreakTealTint, CircleShape)) {
            Box(
                Modifier.align(Alignment.Center).size(6.dp).clip(CircleShape).background(BreakTealTint)
            )
        }
    }
}

@Composable
internal fun MetricCard(modifier: Modifier, title: String, value: String, detail: String) {
    Column(
        modifier.clip(RoundedCornerShape(13.dp)).background(BreakBlueTint).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, color = Muted, style = InterventionMetricLabelStyle)
        Text(value, color = BreakNavy, style = InterventionMetricValueStyle)
        Text(detail, color = Muted, style = InterventionMetricDetailStyle)
    }
}

@Composable
internal fun SuggestionCard(
    modifier: Modifier,
    title: String,
    body: String,
    waterIcon: Boolean
) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp))
            .background(Card)
            .border(1.dp, Outline.copy(alpha = .35f), RoundedCornerShape(16.dp))
            .padding(11.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            SuggestionIcon(waterIcon)
            Text(
                title,
                Modifier.weight(1f),
                color = BreakNavy,
                fontSize = 11.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
            )
        }
        Text(body, color = app.unscroll.ui.theme.Muted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun SuggestionIcon(water: Boolean) {
    Box(
        Modifier.size(28.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (water) BreakTealTint else BreakBlueTint),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(16.dp)) {
            val color = if (water) BreakTeal else BreakBlue
            if (water) {
                val drop = androidx.compose.ui.graphics.Path().apply {
                    val middle = size.width / 2f
                    moveTo(middle, size.height * .06f)
                    cubicTo(size.width * .42f, size.height * .28f, size.width, size.height * .55f, middle, size.height)
                    cubicTo(0f, size.height * .55f, size.width * .58f, size.height * .28f, middle, size.height * .06f)
                    close()
                }
                drawPath(drop, color)
            } else {
                val strokeWidth = 1.6.dp.toPx()
                drawOval(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * .06f, size.height * .22f),
                    size = androidx.compose.ui.geometry.Size(size.width * .88f, size.height * .56f),
                    style = Stroke(width = strokeWidth)
                )
                drawCircle(
                    color = color,
                    radius = strokeWidth * 1.3f,
                    center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                )
            }
        }
    }
}

@Composable
internal fun LabelPill(label: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(
            label,
            Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color = foreground,
            fontSize = 9.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
        )
    }
}
