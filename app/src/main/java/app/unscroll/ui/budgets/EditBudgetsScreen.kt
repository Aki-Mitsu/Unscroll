package app.unscroll.ui.budgets

import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.theme.SmallLabelStyle
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private const val ADJUSTMENT_MB = 50

@Composable
internal fun EditBudgetsScreen(
    modifier: Modifier = Modifier,
    config: BudgetConfig,
    monitoringEnabled: Boolean,
    onSave: (BudgetConfig) -> Unit,
    onCancel: () -> Unit
) {
    var draft by remember(config) { mutableStateOf(config) }
    var selectedNetwork by remember { mutableStateOf(BudgetNetworkType.CELLULAR) }
    BackHandler(onBack = onCancel)

    val allocations = listOf(
        Triple(BudgetConfig.TIKTOK, "TikTok", draft.tiktokDailyMb),
        Triple(BudgetConfig.INSTAGRAM, "Instagram", draft.instagramDailyMb),
        Triple(BudgetConfig.FACEBOOK, "Facebook", draft.facebookDailyMb)
    )
    val wifiAllocations = listOf(
        Triple(BudgetConfig.TIKTOK, "TikTok", draft.wifiCapFor(BudgetConfig.TIKTOK)),
        Triple(BudgetConfig.INSTAGRAM, "Instagram", draft.wifiCapFor(BudgetConfig.INSTAGRAM)),
        Triple(BudgetConfig.FACEBOOK, "Facebook", draft.wifiCapFor(BudgetConfig.FACEBOOK))
    )
    val combinedMb = draft.totalDailyCapMb
    val canSave = allocations.all {
        it.third in BudgetConfig.MIN_APP_CAP_MB..BudgetConfig.MAX_APP_CAP_MB
    } && wifiAllocations.all {
        it.third in BudgetConfig.MIN_APP_CAP_MB..BudgetConfig.MAX_APP_CAP_MB
    } && combinedMb == allocations.sumOf { it.third }

    Column(modifier.fillMaxSize().background(EditCanvas)) {
        EditBudgetsHeader(onBack = onCancel)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ThresholdInfoCard()
            BudgetNetworkSelector(selectedNetwork) { selectedNetwork = it }
            when (selectedNetwork) {
                BudgetNetworkType.CELLULAR -> {
                    NetworkCapacityCard(draft, monitoringEnabled, BudgetNetworkType.CELLULAR)
                    Text("Per-app cellular budgets", color = BudgetMuted, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                    allocations.forEach { (key, name, value) ->
                        AppAllocationCard(
                            name = name,
                            valueMb = value,
                            onValueChange = { updated -> draft = draft.withAppCap(key, updated) },
                            stepMb = ADJUSTMENT_MB,
                            networkLabel = "mobile"
                        )
                    }
                }
                BudgetNetworkType.WIFI -> {
                    NetworkCapacityCard(draft, monitoringEnabled, BudgetNetworkType.WIFI)
                    Text("Per-app Wi-Fi budgets", color = BudgetMuted, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                    wifiAllocations.forEach { (key, name, value) ->
                        AppAllocationCard(
                            name = name,
                            valueMb = value,
                            onValueChange = { updated -> draft = draft.withAppWifiCap(key, updated) },
                            stepMb = ADJUSTMENT_MB,
                            networkLabel = "Wi-Fi"
                        )
                    }
                }
            }
            SaveAndCancelActions(
                canSave = canSave,
                onSave = { onSave(draft) },
                onCancel = onCancel
            )
            EditBudgetPrivacyFooter()
        }
    }
}

private val EditCanvas = app.unscroll.ui.theme.Canvas
