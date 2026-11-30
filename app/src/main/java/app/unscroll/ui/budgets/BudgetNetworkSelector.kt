package app.unscroll.ui.budgets

import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.SurfaceContainerLow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
internal fun BudgetNetworkSelector(
    selected: BudgetNetworkType,
    onSelected: (BudgetNetworkType) -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(SurfaceContainerLow)
            .border(1.dp, SubtleBorder, RoundedCornerShape(11.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(
            BudgetNetworkType.CELLULAR to "Cellular",
            BudgetNetworkType.WIFI to "Wi-Fi"
        ).forEach { (network, label) ->
            val isSelected = network == selected
            Text(
                text = label,
                textAlign = TextAlign.Center,
                color = if (isSelected) PrimaryActionBlue else Muted,
                style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) CardSurface else Color.Transparent)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelected(network) }
                    )
                    .padding(vertical = 8.dp)
            )
        }
    }
}
