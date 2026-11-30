package app.unscroll.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.unscroll.data.local.preferences.BreakPreferences
import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.Teal
import app.unscroll.ui.theme.UnscrollDimensions
import kotlinx.coroutines.delay

@Composable
internal fun BreakInterventionDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var endAtMillis by remember { mutableLongStateOf(BreakPreferences.endAtMillis(context)) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(endAtMillis) {
        while (endAtMillis > nowMillis) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val remainingSeconds = ((endAtMillis - nowMillis).coerceAtLeast(0L) + 999L) / 1_000L
    val breakRunning = endAtMillis > nowMillis
    val breakComplete = endAtMillis > 0L && !breakRunning

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 440.dp).padding(horizontal = 20.dp)
                .background(Card, UnscrollDimensions.SummaryCardShape)
                .border(1.dp, Outline.copy(alpha = 0.55f), UnscrollDimensions.SummaryCardShape)
                .padding(UnscrollDimensions.CardContentPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = PrimaryActionBlueTint,
                shape = UnscrollDimensions.IconContainerShape
            ) {
                BreakCupIcon(
                    modifier = Modifier.padding(14.dp).size(36.dp)
                )
            }
            Text(
                when {
                    breakComplete -> "Break complete"
                    breakRunning -> "Your 5-minute reset"
                    else -> "Take a moment away"
                },
                color = Ink,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                when {
                    breakComplete -> "Nice work stepping away. Return to your apps when you're ready."
                    breakRunning -> "Set your phone down, stretch, and give your eyes a rest."
                    else -> "You've spent a while in a social app. A short pause can help you reset before you continue."
                },
                Modifier.fillMaxWidth(),
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            if (breakRunning) {
                Text(
                    "%d:%02d".format(remainingSeconds / 60, remainingSeconds % 60),
                    color = PrimaryActionBlue,
                    fontSize = 40.sp,
                    lineHeight = 52.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (breakComplete) {
                Button(
                    onClick = {
                        BreakPreferences.clear(context)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryActionBlue,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Done", style = BodyTextStyle.copy(fontWeight = FontWeight.SemiBold))
                }
            } else if (breakRunning) {
                Button(
                    onClick = {
                        BreakPreferences.clear(context)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryActionBlue,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Finish break", style = BodyTextStyle.copy(fontWeight = FontWeight.SemiBold))
                }
            } else {
                Button(
                    onClick = {
                        endAtMillis = BreakPreferences.start(context)
                        nowMillis = System.currentTimeMillis()
                    },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryActionBlue,
                        contentColor = OnPrimary
                    )
                ) {
                    Text("Start my 5-minute break", style = BodyTextStyle.copy(fontWeight = FontWeight.SemiBold))
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = UnscrollDimensions.SecondaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                ) {
                    Text("Maybe later", style = BodyTextStyle.copy(fontWeight = FontWeight.Medium))
                }
            }
        }
    }
}

@Composable
private fun BreakCupIcon(modifier: Modifier = Modifier) {
    Canvas(
        modifier.semantics { contentDescription = "Break reminder" }
    ) {
        val w = size.width
        val h = size.height
        val cupPath = Path().apply {
            moveTo(w * 0.22f, h * 0.34f)
            lineTo(w * 0.70f, h * 0.34f)
            lineTo(w * 0.65f, h * 0.76f)
            quadraticTo(w * 0.46f, h * 0.86f, w * 0.27f, h * 0.76f)
            close()
        }
        drawPath(cupPath, color = Card)
        drawPath(
            cupPath,
            color = PrimaryActionBlue,
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        )
        drawOval(
            color = Teal,
            topLeft = Offset(w * 0.25f, h * 0.30f),
            size = Size(w * 0.42f, h * 0.10f)
        )
        drawArc(
            color = PrimaryActionBlue,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.64f, h * 0.42f),
            size = Size(w * 0.25f, h * 0.26f),
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        )
        drawLine(
            color = PrimaryActionBlue.copy(alpha = 0.65f),
            start = Offset(w * 0.17f, h * 0.88f),
            end = Offset(w * 0.82f, h * 0.88f),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        val steam = Path().apply {
            moveTo(w * 0.40f, h * 0.23f)
            cubicTo(w * 0.30f, h * 0.12f, w * 0.51f, h * 0.12f, w * 0.43f, h * 0.03f)
            moveTo(w * 0.60f, h * 0.23f)
            cubicTo(w * 0.53f, h * 0.16f, w * 0.68f, h * 0.13f, w * 0.63f, h * 0.06f)
        }
        drawPath(
            steam,
            color = PrimaryActionBlue.copy(alpha = 0.75f),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
