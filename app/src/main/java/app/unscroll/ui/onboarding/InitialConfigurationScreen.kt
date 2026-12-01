package app.unscroll.ui.onboarding

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unscroll.data.local.preferences.MonitoredAppsPreferences
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsAppGlyph
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Canvas as AppCanvas
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.PageHeadingStyle
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle
import app.unscroll.ui.theme.UnscrollDimensions

private const val BUDGET_STEP_MB = 50

private data class ConfiguredApp(
    val key: String,
    val name: String,
    val packageName: String?,
    val badge: String,
    val accent: Color
)

@Composable
internal fun InitialConfigurationScreen(
    modifier: Modifier = Modifier,
    config: BudgetConfig,
    selectedAppKeys: Set<String>,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onSave: (BudgetConfig, Set<String>) -> Unit
) {
    val context = LocalContext.current
    var draft by remember(config) { mutableStateOf(config) }
    var selected by remember(selectedAppKeys) { mutableStateOf(selectedAppKeys) }

    val apps = remember(context) {
        listOf(
            ConfiguredApp(
                MonitoredAppsPreferences.TIKTOK, "TikTok",
                findInstalledPackage(context, MonitoredAppsPreferences.TIKTOK),
                "High video prefetch", Color(0xFF18202F)
            ),
            ConfiguredApp(
                MonitoredAppsPreferences.INSTAGRAM, "Instagram",
                findInstalledPackage(context, MonitoredAppsPreferences.INSTAGRAM),
                "Reels & feed", Color(0xFFB54482)
            ),
            ConfiguredApp(
                MonitoredAppsPreferences.FACEBOOK, "Facebook",
                findInstalledPackage(context, MonitoredAppsPreferences.FACEBOOK),
                "Video & stories", Color(0xFF1877F2)
            )
        )
    }
    val detectedCount = apps.count { it.packageName != null }

    Column(
        modifier.fillMaxSize().background(AppCanvas),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingStepHeader(title = "Initial Configuration", step = 2, onBack = onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin)
                .padding(top = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Select Apps & Initial Budgets", color = Ink, style = PageHeadingStyle)
                Text(
                    "Choose which apps to monitor and set optional daily mobile data budgets. Monitoring starts after setup when Usage Access is available.",
                    color = Muted,
                    style = BodyTextStyle
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Monitored Social Media Apps", color = Ink, style = CardTitleStyle, modifier = Modifier.weight(1f))
                Text("$detectedCount Detected", color = app.unscroll.ui.theme.PositiveStatus, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = UnscrollDimensions.StandardCardShape,
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column {
                    apps.forEachIndexed { index, app ->
                        AppSelectionRow(
                            app = app,
                            enabled = app.key in selected,
                            onToggle = { checked ->
                                selected = if (checked) selected + app.key else selected - app.key
                            }
                        )
                        if (index < apps.lastIndex) {
                            HorizontalDivider(
                                Modifier.padding(start = 64.dp, end = 14.dp),
                                color = SubtleBorder.copy(alpha = .7f)
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = UnscrollDimensions.StandardCardShape,
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    Modifier.padding(UnscrollDimensions.CardContentPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsGlyph("settings", PrimaryActionBlue, Modifier.size(20.dp))
                        Text("Set Your Daily Data Budgets", color = Ink, style = CardTitleStyle)
                    }
                    Text(
                        "Choose how much mobile data each monitored app can use in a day. You can change these limits later in Budgets.",
                        color = Muted,
                        style = SupportingTextStyle
                    )
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(PrimaryActionBlueTint).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SettingsGlyph("information", PrimaryActionBlue, Modifier.size(18.dp))
                        Text(
                            "Mobile data budgets only. Wi-Fi use is tracked separately and is not included in these limits.",
                            color = Ink,
                            style = SupportingTextStyle
                        )
                    }
                    apps.forEach { app ->
                        val value = draft.capFor(app.key)
                        BudgetLimitRow(
                            app = app,
                            valueMb = value,
                            onChange = { draft = draft.withAppCap(app.key, it) }
                        )
                    }
                    Text(
                        "You can adjust these daily mobile limits anytime in the Budgets tab.",
                        color = Muted,
                        style = SupportingTextStyle
                    )
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin)
                .padding(top = 6.dp, bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { onSave(draft, selected) },
                modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryActionBlue, contentColor = Color.White)
            ) {
                Text("Save Budgets & Finish  →", style = AppBarTitleStyle)
            }
            Box(
                Modifier.fillMaxWidth().padding(top = 4.dp).height(38.dp)
                    .clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
                    .clickable(onClick = onSkip),
                contentAlignment = Alignment.Center
            ) {
                Text("Skip for Now", color = PrimaryActionBlue, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable
private fun AppSelectionRow(
    app: ConfiguredApp,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(UnscrollDimensions.IconContainerShape)
                .background(PrimaryActionBlueTint),
            contentAlignment = Alignment.Center
        ) {
            SettingsAppGlyph(app.name, app.key, app.accent, Modifier.size(30.dp))
        }
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(app.name, color = Ink, style = CardTitleStyle, maxLines = 1)
            Surface(color = PrimaryActionBlueTint, shape = CircleShape) {
                Text(
                    app.badge,
                    color = PrimaryActionBlue,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    maxLines = 1
                )
            }
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            modifier = Modifier.semantics { contentDescription = "Monitor ${app.name}" },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryActionBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Muted.copy(alpha = .32f)
            )
        )
    }
}

@Composable
private fun BudgetLimitRow(
    app: ConfiguredApp,
    valueMb: Int,
    onChange: (Int) -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .clip(UnscrollDimensions.StandardCardShape)
            .background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier.size(36.dp).clip(UnscrollDimensions.IconContainerShape)
                .background(PrimaryActionBlueTint),
            contentAlignment = Alignment.Center
        ) {
            SettingsAppGlyph(app.name, app.key, app.accent, Modifier.size(28.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                app.name,
                color = Ink,
                style = CardTitleStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text("Daily mobile budget", color = Muted, style = SmallLabelStyle)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            StepButton("−", enabled = valueMb > BudgetConfig.MIN_APP_CAP_MB) {
                onChange((valueMb - BUDGET_STEP_MB).coerceAtLeast(BudgetConfig.MIN_APP_CAP_MB))
            }
            Text(
                "${valueMb} MB",
                modifier = Modifier.width(64.dp).semantics {
                    contentDescription = "${app.name} daily budget ${valueMb} megabytes"
                },
                color = PrimaryActionBlue,
                style = SupportingTextStyle.copy(fontWeight = FontWeight.Bold),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1
            )
            StepButton("+", enabled = valueMb < BudgetConfig.MAX_APP_CAP_MB) {
                onChange((valueMb + BUDGET_STEP_MB).coerceAtMost(BudgetConfig.MAX_APP_CAP_MB))
            }
        }
    }
}

@Composable
private fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(36.dp).clip(CircleShape)
            .clickable(
                enabled = enabled,
                onClickLabel = if (label == "+") "Increase daily budget" else "Decrease daily budget",
                onClick = onClick
            ),
        color = if (enabled) CardSurface else Muted.copy(alpha = .10f),
        shape = CircleShape,
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = if (enabled) PrimaryActionBlue else Muted, style = CardTitleStyle)
        }
    }
}

private fun findInstalledPackage(context: Context, appKey: String): String? =
    MonitoredAppsPreferences.packageNamesFor(appKey).firstOrNull { packageName ->
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getApplicationInfo(packageName, 0)
        }.isSuccess
    }
