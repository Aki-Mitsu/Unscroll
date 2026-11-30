package app.unscroll.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.SmallLabelStyle

private val TimelineTrack = Color(0xFFE5EAFE)
private val TimelineActive = Color(0xFF2563EB)

@Composable
internal fun InterventionTimeline(
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionCounting: Boolean,
    sessionMinutes: Int,
    enabledMinutes: Set<Int>
) {
    val elapsedMinutes = if (monitoring && sessionActive) sessionMinutes.coerceAtLeast(0) else 0
    val activeStages = listOf(15, 25, 35).filter { it in enabledMinutes }
    val stageProgress = activeStages.mapIndexed { index, targetMinute ->
        val startMinute = activeStages.getOrNull(index - 1) ?: 0
        ((elapsedMinutes - startMinute).toFloat() / (targetMinute - startMinute))
            .coerceIn(0f, 1f)
    }
    val animatedProgress = stageProgress.mapIndexed { index, progress ->
        animateFloatAsState(progress, label = "intervention stage ${index + 1} progress")
    }

    Column(
        Modifier.fillMaxWidth().padding(top = 3.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Intervention timer",
                color = Ink,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f)
            )
            Text(
                when {
                    !monitoring -> "Monitoring off"
                    activeStages.isEmpty() -> "No timers enabled"
                    !sessionActive -> "Waiting for session"
                    sessionCounting -> "$elapsedMinutes / ${activeStages.last()} min"
                    elapsedMinutes > 0 -> "Paused · $elapsedMinutes / ${activeStages.last()} min"
                    else -> "Waiting for app use"
                },
                color = Muted,
                style = SmallLabelStyle
            )
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeStages.forEachIndexed { index, minute ->
                val reached = monitoring && sessionActive && elapsedMinutes >= minute
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    androidx.compose.foundation.layout.Box(
                        Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(TimelineTrack)
                    ) {
                        androidx.compose.foundation.layout.Box(
                            Modifier.fillMaxWidth(animatedProgress[index].value)
                                .height(7.dp).clip(CircleShape).background(TimelineActive)
                        )
                    }
                    Text(
                        "$minute min",
                        modifier = Modifier.fillMaxWidth(),
                        color = Ink,
                        fontSize = 10.sp,
                        fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
