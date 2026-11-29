package app.unscroll.ui.budgets

import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class EditableAppBudget(
    val name: String,
    val key: String,
    val icon: String,
    val description: String
)

private val editableApps = listOf(
    EditableAppBudget("TikTok", BudgetConfig.TIKTOK, "▶", "Video and short-form content data"),
    EditableAppBudget("Instagram", BudgetConfig.INSTAGRAM, "◎", "Photos, stories and reels data"),
    EditableAppBudget("Facebook", BudgetConfig.FACEBOOK, "f", "Feed, groups and video data")
)

@Composable
internal fun BudgetsScreen(
    modifier: Modifier = Modifier,
    config: BudgetConfig,
    monitoredAppKeys: Set<String>,
    onConfigChange: (BudgetConfig) -> Unit,
    usage: UsageSnapshot?,
    refreshingUsage: Boolean,
    monitoringEnabled: Boolean,
    monitoringStatus: String,
    onRefreshUsage: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditBudgets: () -> Unit
) {
    var editingApp by remember { mutableStateOf<EditableAppBudget?>(null) }
    val mobileUsage = usage?.mobileBytesFor(monitoredAppKeys)
    val wifiUsage = usage?.wifiBytesFor(monitoredAppKeys)
    val mobileBudget = monitoredAppKeys.sumOf(config::mobileCapFor)
    val activeApps = editableApps.filter { it.key in monitoredAppKeys }

    Column(modifier.fillMaxWidth()) {
        BudgetsHeader(onOpenSettings)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MonitoringStatusBanner(monitoringEnabled, monitoringStatus)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Budgets & Limits", color = BudgetInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Set daily data boundaries for the apps you monitor.",
                    color = BudgetMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                usage?.sampledAtMillis?.takeIf { it > 0L }?.let { sampledAt ->
                    Text(
                        java.text.SimpleDateFormat("'Updated 'h:mm a", java.util.Locale.getDefault())
                            .format(java.util.Date(sampledAt)),
                        color = BudgetMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NetworkUsageCard(
                    title = "Cellular",
                    icon = "▥",
                    usedBytes = mobileUsage,
                    detail = "Daily cap · $mobileBudget MB",
                    progress = mobileUsage?.let { usageProgress(it, mobileBudget) },
                    modifier = Modifier.weight(1f)
                )
                NetworkUsageCard(
                    title = "Wi-Fi",
                    icon = "⌁",
                    usedBytes = wifiUsage,
                    detail = "Tracked separately · no budget",
                    progress = null,
                    modifier = Modifier.weight(1f)
                )
            }

            if (monitoredAppKeys.isEmpty()) {
                UsageUnavailableCard(
                    message = "No apps selected. Turn on an app in Settings to monitor its usage.",
                    onOpenSettings = onOpenSettings
                )
            } else if (usage == null || mobileUsage == null || wifiUsage == null) {
                UsageUnavailableCard(
                    message = when {
                        usage == null -> "Grant Usage Access to read app network totals."
                        mobileUsage == null && wifiUsage == null ->
                            "Mobile and Wi-Fi totals for selected apps aren't available on this device."
                        mobileUsage == null -> "Mobile totals for selected apps aren't available on this device."
                        else -> "Wi-Fi totals for selected apps aren't available on this device."
                    },
                    onOpenSettings = onOpenSettings
                )
            }

            AggregatedSocialLimitCard(config, usage, monitoredAppKeys)

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Tracked Platforms", color = BudgetInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("${activeApps.size} monitored apps", color = BudgetMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = onRefreshUsage, enabled = !refreshingUsage) {
                        Text(if (refreshingUsage) "Updating…" else "Refresh")
                    }
                }
                if (activeApps.isEmpty()) {
                    Text("Enable an app in Settings to see its tracked usage and budget.", color = BudgetMuted, fontSize = 11.sp)
                }
                activeApps.forEach { app ->
                    val savedCap = config.capFor(app.key)
                    AppBudgetCard(
                        name = app.name,
                        fallbackIcon = app.icon,
                        description = app.description,
                        reading = usage?.apps?.firstOrNull { it.name == app.name },
                        mobileBudget = config.mobileCapFor(app.key),
                        savedCap = savedCap,
                        onEdit = { editingApp = app }
                    )
                }
            }

            StudyZonePreferenceCard(config.studyZoneEnabled) {
                onConfigChange(config.copy(studyZoneEnabled = !config.studyZoneEnabled))
            }
            MindfulConsumptionCard()
            EditBudgetsPlaceholder(onClick = onEditBudgets)
            BudgetsFooter()
        }
    }

    editingApp?.let { app ->
        val savedCap = config.capFor(app.key)
        BudgetEditDialog(
            appName = app.name,
            savedCap = savedCap,
            onDecrease = { onConfigChange(config.withAppCap(app.key, savedCap - 25)) },
            onIncrease = { onConfigChange(config.withAppCap(app.key, savedCap + 25)) },
            onDismiss = { editingApp = null }
        )
    }
}
