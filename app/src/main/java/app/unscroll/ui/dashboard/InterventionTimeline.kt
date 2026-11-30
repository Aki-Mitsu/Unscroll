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


    Column(
        Modifier.fillMaxWidth().padding(top = 3.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            activeStages.forEach { minute ->
                val reached = monitoring && sessionActive && elapsedMinutes >= minute
                Text(
                    "$minute min",
                    modifier = Modifier.weight(1f),
                    color = if (reached) TimelineActive else Ink,
                    fontSize = 10.sp,
                    fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
