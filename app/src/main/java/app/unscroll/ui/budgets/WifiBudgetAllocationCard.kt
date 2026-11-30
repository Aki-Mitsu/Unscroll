package app.unscroll.ui.budgets

import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.dashboard.HomeBlueTint
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val WifiCard = Color.White
private val WifiMuted = Muted

@Composable
internal fun WifiBudgetAllocationCard(valueMb: Int, onValueChange: (Int) -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(WifiCard)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Combined Wi-Fi capacity", color = BudgetInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Additional limit across selected apps", color = WifiMuted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$valueMb MB", color = PrimaryActionBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("per day", color = WifiMuted, fontSize = 10.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WifiBudgetStepButton(
                label = "−",
                description = "Decrease combined Wi-Fi capacity",
                enabled = valueMb > BudgetConfig.MIN_APP_CAP_MB,
                onClick = {
                    onValueChange((valueMb - 50).coerceAtLeast(BudgetConfig.MIN_APP_CAP_MB))
                }
            )
            Slider(
                value = valueMb.toFloat(),
                onValueChange = {
                    val stepValue = (it / 50f).roundToInt() * 50
                    onValueChange(stepValue.coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB))
                },
                valueRange = BudgetConfig.MIN_APP_CAP_MB.toFloat()..BudgetConfig.MAX_APP_CAP_MB.toFloat(),
                modifier = Modifier.weight(1f).height(40.dp)
                    .semantics { contentDescription = "Combined Wi-Fi capacity" },
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryActionBlue,
                    activeTrackColor = PrimaryActionBlue,
                    inactiveTrackColor = HomeBlueTint
                )
            )
            WifiBudgetStepButton(
                label = "+",
                description = "Increase combined Wi-Fi capacity",
                enabled = valueMb < BudgetConfig.MAX_APP_CAP_MB,
                onClick = {
                    onValueChange((valueMb + 50).coerceAtMost(BudgetConfig.MAX_APP_CAP_MB))
                }
            )
        }
        Text(
            "This shared limit applies in addition to each app's Wi-Fi budget. Monitoring can alert as either limit approaches or is reached.",
            color = WifiMuted,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )
    }
}

@Composable
private fun WifiBudgetStepButton(
    label: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        Modifier.size(UnscrollDimensions.PrimaryButtonHeight)
            .clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
            .background(if (enabled) HomeBlueTint else app.unscroll.ui.theme.SurfaceContainerLow)
            .clickable(enabled = enabled, onClickLabel = description, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) PrimaryActionBlue else WifiMuted,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
