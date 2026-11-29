package app.unscroll.ui.settings

import app.unscroll.ui.theme.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SettingsBlue = PrimaryActionBlue
private val SettingsBlueTint = PrimaryActionBlueTint
private val WarningTint = Color(0xFFFFF2E8)

@Composable
internal fun SettingsHeader(versionLabel: String = "Settings & Preferences") {
    Row(
        Modifier.fillMaxWidth().background(Card).padding(
            horizontal = UnscrollDimensions.HeaderHorizontalPadding,
            vertical = UnscrollDimensions.HeaderVerticalPadding
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing)
        ) {
            SettingsAppMark(UnscrollDimensions.HeaderBrandMarkSize)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    "UNSCROLL",
                    color = Teal,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
                )
                Text(
                    versionLabel,
                    color = PrimaryText,
                    style = AppBarTitleStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HeaderGlyph("bell")
            HeaderGlyph("profile")
        }
    }
}

@Composable
internal fun SettingsAppMark(size: androidx.compose.ui.unit.Dp = UnscrollDimensions.HeaderBrandMarkSize) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(UnscrollDimensions.HeaderBrandCornerRadius))
            .background(SettingsBlue),
        contentAlignment = Alignment.Center
    ) {
        SettingsGlyph("brand", Color.White, Modifier.size(size * .58f))
    }
}

@Composable
private fun HeaderGlyph(type: String) {
    val profile = type == "profile"
    Surface(
        modifier = Modifier.size(UnscrollDimensions.HeaderActionSize),
        color = if (profile) SettingsBlue else Color.Transparent,
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            SettingsGlyph(type, if (profile) Color.White else Ink, Modifier.size(UnscrollDimensions.HeaderIconSize))
        }
    }
}

@Composable
internal fun SettingsSectionTitle(
    title: String,
    subtitle: String? = null,
    trailingLabel: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Ink, style = SectionHeadingStyle, modifier = Modifier.weight(1f))
            if (trailingLabel != null) {
                Text(trailingLabel, color = SettingsBlue, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
            }
        }
        if (subtitle != null) Text(subtitle, color = Muted, style = SupportingTextStyle.copy(lineHeight = 14.sp))
    }
}

@Composable
internal fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape)
            .background(CardSurface).border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape),
        content = content
    )
}

@Composable
internal fun MonitoringStatusCard(
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionMinutes: Int,
    status: String,
    onToggle: () -> Unit
) {
    SettingsCard {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                SettingsIconTile("monitoring", SettingsBlueTint, SettingsBlue, 34.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text("Monitoring Status", color = Ink, style = CardTitleStyle)
                    Text(if (monitoring) "Running automatically" else "Monitoring is paused", color = Muted, style = SupportingTextStyle)
                }
                SettingsBadge(if (monitoring) "ACTIVE" else "PAUSED", monitoring)
            }
            Text(
                when {
                    !monitoring -> "Monitoring is paused. Resume it whenever you're ready."
                    sessionActive -> "Network-confirmed active time: $sessionMinutes min"
                    status.isNotBlank() -> status
                    else -> "Unscroll checks selected social apps in the background."
                },
                color = Muted,
                style = SupportingTextStyle.copy(lineHeight = 14.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            androidx.compose.foundation.layout.Spacer(Modifier.fillMaxWidth().height(0.5.dp).background(SubtleDivider))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(
                    onClick = onToggle,
                    modifier = Modifier.height(UnscrollDimensions.PrimaryButtonHeight),
                    shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (monitoring) SettingsBlueTint else SettingsBlue,
                        contentColor = if (monitoring) SettingsBlue else Color.White
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SettingsGlyph(if (monitoring) "pause" else "play", if (monitoring) SettingsBlue else Color.White, Modifier.size(12.dp))
                        Text(if (monitoring) "Pause Monitoring" else "Resume Monitoring", style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
    }
}

@Composable
internal fun MonitoredAppsCard(
    apps: List<MonitoredAppSetting>,
    onEnabledChange: (String, Boolean) -> Unit
) {
    SettingsCard {
        apps.forEachIndexed { index, app ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                SettingsAppIconTile(app.name, app.key, app.tint, 32.dp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(app.name, color = Ink, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold))
                    Text(app.description, color = Muted, style = SmallLabelStyle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Switch(
                    checked = app.enabled,
                    onCheckedChange = { onEnabledChange(app.key, it) },
                    modifier = Modifier.size(width = 42.dp, height = 30.dp),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SettingsBlue,
                        checkedBorderColor = SettingsBlue,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFD4D9E5),
                        uncheckedBorderColor = Color(0xFF9AA4B2)
                    )
                )
            }
            if (index < apps.lastIndex) SettingsDivider()
        }
    }
}

@Composable
internal fun SettingsPermissionRow(
    icon: String,
    title: String,
    description: String,
    status: String,
    granted: Boolean,
    actionLabel: String,
    warning: Boolean = false,
    onManage: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (warning && !granted) Modifier.clip(RoundedCornerShape(10.dp)).background(WarningTint) else Modifier)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SettingsIconTile(
            icon,
            if (!granted) Color(0xFFFFE3C2) else SettingsBlueTint,
            if (!granted) Amber else SettingsBlue,
            30.dp
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = Ink, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            SettingsBadge(status, granted)
            Text(description, color = Muted, style = SmallLabelStyle.copy(lineHeight = 14.sp), maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
        Button(
            onClick = onManage,
            shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (warning && !granted) Color(0xFFF59E0B) else SettingsBlueTint,
                contentColor = if (warning && !granted) Color.White else SettingsBlue
            ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 2.dp),
            modifier = Modifier.width(108.dp).height(UnscrollDimensions.PrimaryButtonHeight)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(actionLabel, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                SettingsGlyph("external", if (warning && !granted) Color.White else SettingsBlue, Modifier.size(12.dp))
            }
        }
    }
}

@Composable
internal fun SettingsBadge(label: String, granted: Boolean) {
    val attentionNeeded = !granted
    val background = if (granted) Color(0xFFDDF8F1) else Color(0xFFFFE3C2)
    val foreground = if (granted) Color(0xFF087E72) else Color(0xFF9A4D00)
    Surface(color = background, shape = CircleShape) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (attentionNeeded) SettingsGlyph("warning", foreground, Modifier.size(10.dp))
            Text(label, color = foreground, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold), maxLines = 1)
        }
    }
}

internal data class MonitoredAppSetting(
    val key: String,
    val name: String,
    val description: String,
    val tint: Color,
    val enabled: Boolean
)
