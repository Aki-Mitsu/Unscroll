package app.unscroll.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import app.unscroll.ui.theme.Canvas as AppCanvas
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.PositiveStatus
import app.unscroll.ui.theme.PositiveStatusTint
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.UnscrollDimensions
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.WarningStatus
import app.unscroll.ui.theme.WarningStatusTint
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle
import app.unscroll.ui.settings.SettingsGlyph

private val WelcomeBlue = PrimaryActionBlue
private val WelcomeMint = PositiveStatusTint
private val WelcomeTeal = PositiveStatus
private val WelcomeLavender = PrimaryActionBlueTint
private val WelcomeBorder = SubtleBorder

@Composable
internal fun WelcomeOnboardingScreen(
    modifier: Modifier = Modifier,
    onGetStarted: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().background(AppCanvas),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin)
                .padding(top = 14.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OnboardingBrandMark(UnscrollDimensions.HeaderBrandMarkSize)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Unscroll",
                        color = Ink,
                        style = AppBarTitleStyle
                    )
                    Text(
                        "Mindful Digital Balance",
                        color = Muted,
                        style = SupportingTextStyle
                    )
                }
                Row(
                    Modifier.clip(CircleShape).background(WelcomeMint)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsGlyph("privacy", WelcomeTeal, Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Local & Private", color = WelcomeTeal, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CardSurface,
                shape = UnscrollDimensions.SummaryCardShape,
                shadowElevation = 1.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, WelcomeBorder)
            ) {
                Column(
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.fillMaxWidth().height(190.dp), contentAlignment = Alignment.Center) {
                        WelcomeActivityIllustration(Modifier.size(180.dp))
                        InfoPill(
                            Modifier.align(Alignment.TopStart).padding(start = 4.dp, top = 8.dp),
                            text = "Network Packet Pace",
                            dotColor = WelcomeBlue,
                            background = WelcomeLavender
                        )
                        InfoPill(
                            Modifier.align(Alignment.BottomEnd).padding(end = 2.dp, bottom = 2.dp),
                            text = "Mindful Break Nudges",
                            dotColor = WelcomeTeal,
                            background = WelcomeMint
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Reclaim your focus from infinite video feeds without invasive screen tracking.",
                        color = Ink,
                        style = BodyTextStyle.copy(fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }

            FeatureCard(
                title = "Network Packet Pace",
                badge = "Automated",
                detail = "Uses Android’s available per-app mobile and Wi-Fi totals; readings may be delayed.",
                tileColor = WelcomeLavender,
                iconColor = WelcomeBlue,
                icon = FeatureIcon.Network
            )
            FeatureCard(
                title = "Session Activity",
                badge = "Best effort",
                detail = "Combines foreground app activity with available network samples. Android may delay readings.",
                tileColor = WelcomeMint,
                iconColor = WelcomeTeal,
                icon = FeatureIcon.Time
            )
            FeatureCard(
                title = "Non-Punitive Interventions",
                badge = "15 • 25 • 35m",
                detail = "Gentle breathing prompts, reminders, and break experiences encourage intentional pauses.",
                tileColor = WarningStatusTint,
                iconColor = WarningStatus,
                icon = FeatureIcon.Calm
            )

            Row(
                Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape)
                    .background(WelcomeLavender).padding(UnscrollDimensions.CardContentPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(UnscrollDimensions.IconContainerSize)
                        .clip(UnscrollDimensions.IconContainerShape).background(WelcomeMint),
                    contentAlignment = Alignment.Center
                ) {
                    SettingsGlyph("privacy", WelcomeTeal, Modifier.size(UnscrollDimensions.StandardIconSize))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("ON-DEVICE PREFERENCES", color = Ink, style = SmallLabelStyle.copy(fontWeight = FontWeight.Bold))
                    Text(
                        "Your session and budget settings stay on this phone. No screen or message content is read.",
                        color = Muted, style = SupportingTextStyle.copy(lineHeight = 18.sp)
                    )
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin).padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(containerColor = WelcomeBlue, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
            ) {
                Text("Get Started   →", style = CardTitleStyle)
            }
            Spacer(Modifier.height(8.dp))
            Text("Quick setup • No account needed", color = Muted, style = SmallLabelStyle)
        }
    }
}

@Composable
private fun InfoPill(
    modifier: Modifier = Modifier,
    text: String,
    dotColor: Color,
    background: Color
) {
    Row(
        modifier.clip(CircleShape).background(background).padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(7.dp))
        Text(text, color = Ink, style = SmallLabelStyle)
    }
}

@Composable
private fun WelcomeActivityIllustration(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "welcome illustration")
    val pulse by transition.animateFloat(
        initialValue = .88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing pulse"
    )
    val orbitDegrees by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbiting accents"
    )

    Canvas(modifier) {
        val center = this.center
        val maxRadius = size.minDimension * .47f
        val pale = WelcomeLavender
        drawCircle(pale, radius = maxRadius, center = center, style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 4.dp.toPx()))))
        drawCircle(pale, radius = maxRadius * .76f, center = center, style = Stroke(2.dp.toPx()))
        drawCircle(WelcomeMint, radius = maxRadius * .53f * pulse, center = center, style = Stroke(2.5.dp.toPx()))
        drawCircle(WelcomeBlue, radius = maxRadius * .34f * pulse, center = center, style = Stroke(2.dp.toPx()))

        val starOuter = 13.dp.toPx() * pulse
        val starInner = 4.dp.toPx() * pulse
        val star = Path().apply {
            moveTo(center.x, center.y - starOuter)
            lineTo(center.x + starInner, center.y - starInner)
            lineTo(center.x + starOuter, center.y)
            lineTo(center.x + starInner, center.y + starInner)
            lineTo(center.x, center.y + starOuter)
            lineTo(center.x - starInner, center.y + starInner)
            lineTo(center.x - starOuter, center.y)
            lineTo(center.x - starInner, center.y - starInner)
            close()
        }
        drawPath(star, WelcomeBlue)
        drawCircle(WelcomeTeal, radius = 4.dp.toPx(), center = androidx.compose.ui.geometry.Offset(center.x, center.y + 8.dp.toPx()))

        val orbitRadius = maxRadius * .58f
        val angle = orbitDegrees * (PI.toFloat() / 180f)
        val blueDot = androidx.compose.ui.geometry.Offset(
            center.x + cos(angle) * orbitRadius,
            center.y + sin(angle) * orbitRadius
        )
        val tealDot = androidx.compose.ui.geometry.Offset(
            center.x - cos(angle) * orbitRadius,
            center.y - sin(angle) * orbitRadius
        )
        drawCircle(WelcomeBlue.copy(alpha = .55f), radius = 4.dp.toPx(), center = blueDot)
        drawCircle(WelcomeTeal.copy(alpha = .7f), radius = 4.dp.toPx(), center = tealDot)
    }
}

private enum class FeatureIcon { Network, Time, Calm }

@Composable
private fun FeatureCard(
    title: String,
    badge: String,
    detail: String,
    tileColor: Color,
    iconColor: Color,
    icon: FeatureIcon
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = UnscrollDimensions.StandardCardShape,
        color = CardSurface,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, WelcomeBorder)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                Modifier.size(UnscrollDimensions.IconContainerSize)
                    .clip(UnscrollDimensions.IconContainerShape).background(tileColor),
                contentAlignment = Alignment.Center
            ) {
                FeatureGlyph(icon = icon, color = iconColor)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title,
                        modifier = Modifier.weight(1f),
                        color = Ink,
                        style = CardTitleStyle,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        badge,
                        Modifier.clip(CircleShape).background(WelcomeLavender).padding(horizontal = 9.dp, vertical = 5.dp),
                        color = if (badge == "15 • 25 • 35m") WarningStatus else WelcomeBlue,
                        style = SmallLabelStyle,
                        maxLines = 1
                    )
                }
                Text(detail, color = Muted, style = SupportingTextStyle.copy(fontSize = 13.sp, lineHeight = 18.sp))
            }
        }
    }
}

@Composable
private fun FeatureGlyph(icon: FeatureIcon, color: Color) {
    val glyph = when (icon) {
        FeatureIcon.Network -> "usage"
        FeatureIcon.Time -> "brand"
        FeatureIcon.Calm -> "gentle"
    }
    SettingsGlyph(glyph, color, Modifier.size(UnscrollDimensions.StandardIconSize))
}
