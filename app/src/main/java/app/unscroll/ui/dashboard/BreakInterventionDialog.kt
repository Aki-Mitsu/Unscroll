package app.unscroll.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.Soft
import app.unscroll.ui.theme.Teal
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
                .background(Card, RoundedCornerShape(24.dp))
                .border(1.dp, Outline, RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(color = Soft, shape = RoundedCornerShape(18.dp)) {
                Text(
                    if (breakComplete) "✓" else "☕",
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    color = Teal,
                    fontSize = 30.sp
                )
            }
            Text(
                when {
                    breakComplete -> "Break complete"
                    breakRunning -> "Your 5-minute reset"
                    else -> "Take a moment away"
                },
                color = Ink,
                fontSize = 25.sp,
                lineHeight = 31.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                when {
                    breakComplete -> "Nice work stepping away. Return to your apps when you're ready."
                    breakRunning -> "Set your phone down, stretch, and give your eyes a rest."
                    else -> "You've spent a while in a social app. A short pause can help you reset before you continue."
                },
                color = Muted,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            if (breakRunning) {
                Text(
                    "%d:%02d".format(remainingSeconds / 60, remainingSeconds % 60),
                    color = Teal,
                    fontSize = 44.sp,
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
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
                ) {
                    Text("Done", modifier = Modifier.padding(vertical = 4.dp))
                }
            } else if (breakRunning) {
                Button(
                    onClick = {
                        BreakPreferences.clear(context)
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
                ) {
                    Text("Finish break", modifier = Modifier.padding(vertical = 4.dp))
                }
            } else {
                Button(
                    onClick = {
                        endAtMillis = BreakPreferences.start(context)
                        nowMillis = System.currentTimeMillis()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
                ) {
                    Text("Start my 5-minute break", modifier = Modifier.padding(vertical = 4.dp))
                }
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Maybe later", color = Ink)
                }
            }
        }
    }
}
