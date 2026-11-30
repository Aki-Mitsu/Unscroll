package app.unscroll.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.Canvas
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.UnscrollDimensions

@Composable
internal fun TenMinuteBreakDialog(
    remainingSeconds: Long,
    breakRunning: Boolean,
    breakComplete: Boolean,
    onStart: () -> Unit,
    onFinish: () -> Unit,
    onDone: () -> Unit,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(UnscrollDimensions.SummaryCardCornerRadius)
    val timeText = when {
        breakComplete -> "00:00"
        breakRunning -> "%d:%02d".format(remainingSeconds / 60L, remainingSeconds % 60L)
        else -> "10:00"
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 400.dp).padding(horizontal = 20.dp)
                .background(Card, shape)
                .border(1.dp, Outline.copy(alpha = 0.55f), shape)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Surface(color = PrimaryActionBlueTint, shape = CircleShape) {
                Text(
                    "FULL BREAK  ·  10 MIN",
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    color = PrimaryActionBlue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                Modifier.size(64.dp)
                    .background(PrimaryActionBlueTint, UnscrollDimensions.IconContainerShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text("10", color = PrimaryActionBlue, fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                    Text("MIN", color = PrimaryActionBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold, lineHeight = 12.sp)
                }
            }

            Text(
                when {
                    breakComplete -> "Break complete"
                    breakRunning -> "Your break is underway"
                    else -> "Step away for ten minutes"
                },
                color = Ink,
                fontSize = 21.sp,
                lineHeight = 27.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Text(
                when {
                    breakComplete -> "Your mindful break is complete. Return when you're ready."
                    breakRunning -> "Set your phone down, stretch, and let your eyes rest."
                    else -> "A short pause can give your eyes and attention a chance to reset before you continue."
                },
                Modifier.fillMaxWidth(),
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )

            Column(
                Modifier.fillMaxWidth()
                    .background(Canvas, RoundedCornerShape(UnscrollDimensions.StandardCardCornerRadius))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    when {
                        breakComplete -> "BREAK FINISHED"
                        breakRunning -> "TIME REMAINING"
                        else -> "PLANNED BREAK"
                    },
                    color = Muted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    timeText,
                    color = PrimaryActionBlue,
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                onClick = when {
                    breakComplete -> onDone
                    breakRunning -> onFinish
                    else -> onStart
                },
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = UnscrollDimensions.PrimaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryActionBlue,
                    contentColor = OnPrimary
                )
            ) {
                Text(
                    when {
                        breakComplete -> "Done"
                        breakRunning -> "Finish break"
                        else -> "Start my 10-minute break"
                    },
                    style = BodyTextStyle.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            if (!breakComplete) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = UnscrollDimensions.SecondaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink)
                ) {
                    Text(
                        if (breakRunning) "Return to intervention" else "Maybe later",
                        style = BodyTextStyle.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }
    }
}
