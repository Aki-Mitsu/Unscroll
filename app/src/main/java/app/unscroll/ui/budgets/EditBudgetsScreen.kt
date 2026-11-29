package app.unscroll.ui.budgets

import app.unscroll.domain.budgets.BudgetConfig
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private const val ADJUSTMENT_MB = 50
private data class BudgetPreset(val name: String, val totalMb: Int)

private val budgetPresets = listOf(
    BudgetPreset("Minimal", 1_200),
    BudgetPreset("Default", 2_400),
    BudgetPreset("Relaxed", 4_000)
)

@Composable
internal fun EditBudgetsScreen(
    modifier: Modifier = Modifier,
    config: BudgetConfig,
    monitoringEnabled: Boolean,
    onSave: (BudgetConfig) -> Unit,
    onCancel: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var draft by remember(config) { mutableStateOf(config) }
    BackHandler(onBack = onCancel)

    val allocations = listOf(
        Triple(BudgetConfig.TIKTOK, "TikTok", draft.tiktokDailyMb),
        Triple(BudgetConfig.INSTAGRAM, "Instagram", draft.instagramDailyMb),
        Triple(BudgetConfig.FACEBOOK, "Facebook", draft.facebookDailyMb)
    )
    val combinedMb = draft.totalDailyCapMb
    val canSave = allocations.all {
        it.third in BudgetConfig.MIN_APP_CAP_MB..BudgetConfig.MAX_APP_CAP_MB
    } && combinedMb == allocations.sumOf { it.third }

    Column(modifier.fillMaxSize().background(EditCanvas)) {
        EditBudgetsHeader(onBack = onCancel, onProfile = onOpenSettings)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThresholdInfoCard()
            CombinedCapCard(draft, monitoringEnabled)
            allocations.forEach { (key, name, value) ->
                AppAllocationCard(
                    name = name,
                    valueMb = value,
                    onValueChange = { updated -> draft = draft.withAppCap(key, updated) },
                    stepMb = ADJUSTMENT_MB
                )
            }
            QuickBalancePresets(
                presets = budgetPresets.map { it.name to it.totalMb },
                selectedTotalMb = combinedMb,
                onSelect = { total -> draft = distributeTotal(draft, total) }
            )
            SaveAndCancelActions(
                canSave = canSave,
                onSave = { onSave(draft) },
                onCancel = onCancel
            )
            EditBudgetPrivacyFooter()
        }
    }
}

private fun distributeTotal(config: BudgetConfig, targetMb: Int): BudgetConfig {
    val oldValues = listOf(config.tiktokDailyMb, config.instagramDailyMb, config.facebookDailyMb)
    val minimum = BudgetConfig.MIN_APP_CAP_MB
    val distributable = targetMb - minimum * oldValues.size
    val totalWeight = oldValues.sum().coerceAtLeast(1)
    val shares = oldValues.map { distributable.toLong() * it / totalWeight }
    val remainders = oldValues.map { distributable.toLong() * it % totalWeight }
    val result = shares.map { it.toInt() + minimum }.toMutableList()
    val unassigned = targetMb - result.sum()
    val remainderOrder = remainders.indices.sortedByDescending { remainders[it] }
    repeat(unassigned) { index -> result[remainderOrder[index]] += 1 }
    return config.copy(
        tiktokDailyMb = result[0],
        instagramDailyMb = result[1],
        facebookDailyMb = result[2]
    )
}

private val EditCanvas = Color(0xFFF9F7FF)
