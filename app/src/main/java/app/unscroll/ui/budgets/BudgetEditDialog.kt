package app.unscroll.ui.budgets

import app.unscroll.ui.theme.Track
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.dashboard.HomeBlueTint
import app.unscroll.domain.budgets.BudgetConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val EditBlue = PrimaryActionBlue
private val EditBlueTint = HomeBlueTint

@Composable
internal fun BudgetEditDialog(
    appName: String,
    savedCap: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit $appName budget", color = BudgetInk, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Saved daily app limit", color = BudgetMuted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    EditStepButton("−", enabled = savedCap > BudgetConfig.MIN_APP_CAP_MB, onClick = onDecrease)
                    Text("$savedCap MB", color = BudgetInk, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    EditStepButton("+", enabled = savedCap < BudgetConfig.MAX_APP_CAP_MB, onClick = onIncrease)
                }
                Text(
                    "Each change is saved immediately and sets this app's daily mobile data budget.",
                    color = BudgetMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done", color = EditBlue) } }
    )
}

@Composable
private fun EditStepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
            .background(if (enabled) EditBlueTint else Track)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (enabled) EditBlue else BudgetMuted, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
