package app.unscroll.ui.alerts

import app.unscroll.ui.theme.Canvas
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.Outline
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
internal fun FullBreakScreen(
    modifier: Modifier = Modifier,
    presentation: InterventionPresentation,
    onSnooze: () -> Boolean,
    onDismiss: () -> Unit
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var endAtMillis by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf<String?>(null) }
    var showBreakDialog by remember { mutableStateOf(false) }

    LaunchedEffect(endAtMillis) {
        while (endAtMillis > System.currentTimeMillis()) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
        nowMillis = System.currentTimeMillis()
    }

    val breakRunning = endAtMillis > nowMillis
    val breakComplete = endAtMillis > 0L && !breakRunning
    val remainingSeconds = ((endAtMillis - nowMillis).coerceAtLeast(0L) + 999L) / 1_000L
    val durationLabel = presentation.sessionDurationMillis?.let(::formatDurationMinutes) ?: "Unavailable"
    val appLabel = presentation.appName ?: "Monitored app"

    Column(
        modifier.fillMaxSize()
            .background(Canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BreakHeader(
            testPreview = presentation.testPreview,
            onDismiss = onDismiss
        )

        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            BreakIllustration()
            LabelPill(
                if (presentation.testPreview) "35 MIN PREVIEW" else "35 MIN DETECTED",
                Color.White,
                BreakBlue
            )
            Text(
                when {
                    breakComplete -> "Break complete"
                    breakRunning -> "Your 10-minute break"
                    else -> "Time for a Mindful Break"
                },
                color = BreakNavy,
                fontSize = 25.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                if (presentation.testPreview) {
                    "This is a manual preview, not a detected session. Take a moment for your eyes, posture, and attention."
                } else {
                    "Unscroll reached the full-break stage. Take an intentional pause before returning to your app."
                },
                Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
        }

        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Card)
                .border(1.dp, Outline.copy(alpha = .45f), RoundedCornerShape(20.dp))
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(BreakBlueTint)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                AppMark()
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(appLabel, color = BreakNavy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (presentation.testPreview) "Example identity · preview only"
                        else "Intervention opened from Unscroll",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
                LabelPill("LEVEL 3 · BREAK", BreakTealTint, BreakTeal)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Session duration",
                    value = durationLabel,
                    detail = if (presentation.testPreview) "Selected test stage" else "Confirmed active time"
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Network usage",
                    value = presentation.networkBytes?.let(::formatBytes) ?: "Not measured",
                    detail = if (presentation.networkBytes == null) {
                        if (presentation.testPreview) "Unavailable in this preview" else "No current reading"
                    } else "Reading provided"
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Daily Intention Balance",
                        color = BreakNavy,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Not measured",
                        color = BreakBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    Modifier.fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(BreakLine)
                )
                Text(
                    if (presentation.testPreview) {
                        "Daily balance is unavailable in this test presentation."
                    } else {
                        "Daily balance data is not available."
                    },
                    color = Muted,
                    fontSize = 9.sp,
                    lineHeight = 13.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SuggestionCard(
                Modifier.weight(1f),
                title = "Hydrate & Stretch",
                body = "Sip cool water and roll your shoulders back slowly.",
                waterIcon = true
            )
            SuggestionCard(
                Modifier.weight(1f),
                title = "Rest Your Eyes",
                body = "Look into the distance and let your eyes relax.",
                waterIcon = false
            )
        }

        if (breakRunning) {
            Text(
                "%d:%02d".format(remainingSeconds / 60L, remainingSeconds % 60L),
                Modifier.fillMaxWidth(),
                color = BreakBlue,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = { endAtMillis = 0L },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BreakBlue)
            ) {
                Text("Finish break", Modifier.padding(vertical = 6.dp))
            }
        } else if (breakComplete) {
            Button(
                onClick = { endAtMillis = 0L; onDismiss() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BreakBlue)
            ) {
                Text("Done", Modifier.padding(vertical = 6.dp))
            }
        } else {
            Button(
                onClick = {
                    showBreakDialog = true
                    message = null
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BreakBlue)
            ) {
                Text(
                    "Take a 10-Minute Break",
                    Modifier.padding(vertical = 7.dp),
                    fontWeight = FontWeight.Bold
                )
            }
            OutlinedButton(
                onClick = {
                    if (onSnooze()) onDismiss()
                    else message = "Couldn't schedule the reminder. Check notification access and try again."
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BreakBlue)
            ) {
                Text(
                    "Snooze Prompt (5 mins)",
                    Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Dismiss & Continue Using $appLabel", color = BreakNavy)
            }
        }

        Surface(color = BreakBlueTint, shape = RoundedCornerShape(15.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("✓", color = BreakTeal, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    message ?: if (presentation.testPreview) {
                        "Manual preview only. No overlay permission is used, and Unscroll never closes other apps."
                    } else {
                        "Opened from an Android notification. Unscroll does not use an overlay or forcibly close apps."
                    },
                    Modifier.weight(1f),
                    color = Muted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }
    }

    if (showBreakDialog) {
        TenMinuteBreakDialog(
            remainingSeconds = remainingSeconds,
            breakRunning = breakRunning,
            breakComplete = breakComplete,
            onStart = {
                endAtMillis = System.currentTimeMillis() + 10 * 60_000L
                nowMillis = System.currentTimeMillis()
                message = null
            },
            onFinish = {
                endAtMillis = 0L
                nowMillis = System.currentTimeMillis()
                showBreakDialog = false
            },
            onDone = {
                endAtMillis = 0L
                onDismiss()
            },
            onDismiss = { showBreakDialog = false }
        )
    }
}

private fun formatDurationMinutes(millis: Long): String {
    val minutes = (millis.coerceAtLeast(0L) / 60_000L).toInt()
    return "$minutes min"
}

private fun formatBytes(bytes: Long): String =
    "%.1f MB".format(bytes.coerceAtLeast(0L) / (1024.0 * 1024.0))
