package app.unscroll.ui.alerts

import app.unscroll.ui.theme.Canvas
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val AlarmAmber = Color(0xFF8A4B08)
private val AlarmAmberTint = Color(0xFFFFE1BA)
private val DurationTint = Color(0xFFFFF4E8)
private val AlarmBlue = BreakBlue
private val AlarmBlueTint = BreakBlueTint
private val CycleRed = Color(0xFFB42318)
private val CycleRedTint = Color(0xFFFFE6E4)

@Composable
internal fun FrictionAlarmScreen(
    modifier: Modifier = Modifier,
    presentation: InterventionPresentation,
    onTakePause: () -> Unit,
    onSnooze: () -> Boolean,
    onDismiss: () -> Unit
) {
    var breathing by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(breathing) {
        if (breathing) {
            while (true) {
                delay(4_000L)
                breathPhase = (breathPhase + 1) % 3
            }
        } else {
            breathPhase = 0
        }
    }

    val breathText = listOf(
        "Breathe in slowly",
        "Hold gently",
        "Breathe out slowly"
    )[breathPhase]
    val duration = presentation.sessionDurationMillis?.let(::formatDurationMinutes) ?: "Unavailable"

    Column(
        modifier.fillMaxSize()
            .background(Canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatusHeader(testPreview = presentation.testPreview, guidedDemo = presentation.guidedDemo)

        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Card)
                .border(1.dp, Outline.copy(alpha = .55f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = AlarmAmberTint, shape = CircleShape) {
                Text(
                    "LEVEL 2  ·  FRICTION ALARM  ·  25 MIN",
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    color = AlarmAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AppIdentity(
                appName = presentation.appName ?: "Monitored app",
                testPreview = presentation.testPreview,
                guidedDemo = presentation.guidedDemo
            )

            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(DurationTint)
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Text(
                    when {
                        presentation.guidedDemo -> "SIMULATED SESSION DURATION"
                        presentation.testPreview -> "SELECTED PREVIEW DURATION"
                        else -> "CONFIRMED ACTIVE DURATION"
                    },
                    color = AlarmAmber,
                    style = InterventionMetricLabelStyle
                )
                Text(
                    duration,
                    color = AlarmAmber,
                    fontSize = 38.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.Bold
                )
                if (presentation.testPreview || presentation.guidedDemo) {
                    Text(
                        if (presentation.guidedDemo) {
                            "Simulated duration for the Guided Demo; this is not a detected session."
                        } else "This is the selected test stage, not a measured scrolling session.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }

                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White)
                        .padding(horizontal = 11.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DataMark()
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Network usage",
                            color = Ink,
                            style = InterventionMetricLabelStyle
                        )
                        Text(
                            presentation.networkBytes?.let(::formatBytes) ?: "Not measured",
                            color = Muted,
                            style = InterventionMetricDetailStyle.copy(fontSize = 11.sp, lineHeight = 14.sp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    when {
                        presentation.guidedDemo -> "Guided Demo · Friction Alarm"
                        presentation.testPreview -> "Friction Alarm Preview"
                        else -> "Sustained Scrolling Detected"
                    },
                    color = Ink,
                    fontSize = 20.sp,
                    lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (presentation.guidedDemo) {
                        "This is a guided demonstration using simulated session details, not a real detection."
                    } else if (presentation.testPreview) {
                        "Preview this 25-minute intervention. No real scrolling session was detected."
                    } else {
                        "Unscroll reached the friction-alarm stage. Take a short pause or choose when to continue."
                    },
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }

            SomaticReset(
                breathing = breathing,
                breathText = breathText,
                onToggle = { breathing = !breathing }
            )

            Button(
                onClick = { message = null; onTakePause() },
                modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlarmBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Take a 5-Min Pause Now", style = InterventionPrimaryButtonTextStyle)
            }

            Button(
                onClick = {
                    if (onSnooze()) onDismiss()
                    else message = "Couldn't schedule the reminder. Check notification access and try again."
                },
                modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.SecondaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AlarmBlueTint,
                    contentColor = AlarmBlue
                )
            ) {
                Text("Snooze Alarm (5 mins)", style = InterventionSecondaryButtonTextStyle)
            }

            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Dismiss & Continue Session  ›",
                    color = Ink,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                message ?: if (presentation.guidedDemo) {
                    "DEMO ONLY · No real session, usage record, or intervention stage was changed."
                } else if (presentation.testPreview) {
                    "This preview does not change session tracking or intervention stages."
                } else {
                    "Dismissing closes this screen; monitoring continues according to your settings."
                },
                Modifier.fillMaxWidth(),
                color = if (message == null) Muted else AlarmAmber,
                fontSize = 10.sp,
                lineHeight = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatusHeader(testPreview: Boolean, guidedDemo: Boolean) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AlarmAmberTint)
            .padding(horizontal = 13.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            Modifier.size(25.dp).clip(CircleShape).background(Color.White.copy(alpha = .72f)),
            contentAlignment = Alignment.Center
        ) {
            Text("!", color = AlarmAmber, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            when {
                guidedDemo -> "Guided Demo · Stage 2"
                testPreview -> "Stage 2 Preview"
                else -> "Stage 2 Intervention Active"
            },
            Modifier.weight(1f),
            color = AlarmAmber,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Surface(color = Color(0xFFFFCF91), shape = CircleShape) {
            Text(
                if (guidedDemo) "DEMO" else "Elevated Urgency",
                Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                color = AlarmAmber,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun AppIdentity(appName: String, testPreview: Boolean, guidedDemo: Boolean) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        AppMark()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(appName, color = Ink, style = CardTitleStyle.copy(fontWeight = FontWeight.Bold))
            Text(
                when {
                    guidedDemo -> "Simulated app identity · demo only"
                    testPreview -> "Example identity · preview only"
                    else -> "Sustained scrolling session"
                },
                color = Muted,
                style = InterventionIdentitySubtitleStyle
            )
        }
        if (guidedDemo) {
            Pill("DEMO", AlarmBlueTint, AlarmBlue)
        } else if (testPreview) {
            Pill("PREVIEW", CycleRedTint, CycleRed)
        }
    }
}

@Composable
private fun SomaticReset(
    breathing: Boolean,
    breathText: String,
    onToggle: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(AlarmBlueTint)
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Somatic Reset", color = AlarmBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                if (breathing) "Guide in progress" else "Optional breathing guide",
                color = Muted,
                fontSize = 10.sp
            )
        }
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            BreathMark()
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    if (breathing) breathText else "Take 3 comfortable belly breaths",
                    color = Ink,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text("Follow your own pace.", color = Muted, fontSize = 10.sp)
            }
        }
        OutlinedButton(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.SecondaryButtonHeight),
            shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlarmBlue)
        ) {
            Text(
                if (breathing) "Stop breathing guide" else "Start breathing guide",
                style = InterventionSecondaryButtonTextStyle
            )
        }
    }
}

@Composable
private fun DataMark() {
    Box(
        Modifier.size(28.dp).clip(CircleShape).background(DurationTint),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(AlarmAmber))
    }
}

@Composable
private fun BreathMark() {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(12.dp, 20.dp, 28.dp, 20.dp, 12.dp).forEachIndexed { index, height ->
            Box(
                Modifier.size(width = 4.dp, height = height)
                    .clip(CircleShape)
                    .background(if (index < 3) AlarmAmber else AlarmBlue)
            )
        }
    }
}

@Composable
private fun Pill(label: String, background: Color, foreground: Color) {
    Surface(color = background, shape = CircleShape) {
        Text(
            label,
            Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            color = foreground,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatDurationMinutes(millis: Long): String {
    val minutes = (millis.coerceAtLeast(0L) / 60_000L).toInt()
    return "$minutes min"
}

private fun formatBytes(bytes: Long): String =
    "%.1f MB".format(bytes.coerceAtLeast(0L) / (1024.0 * 1024.0))
