package app.unscroll.ui.settings

import app.unscroll.ui.alerts.StatusPill
import app.unscroll.ui.theme.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun SettingsPermissionRow(
    title: String,
    description: String,
    granted: Boolean,
    actionLabel: String,
    pillColor: Color,
    pillText: Color,
    grantedLabel: String = "Granted",
    deniedLabel: String = "Not granted",
    onAction: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                modifier = Modifier.weight(1f),
                color = Ink,
                style = CardTitleStyle
            )
            Spacer(Modifier.width(8.dp))
            StatusPill(
                if (granted) grantedLabel else deniedLabel,
                pillColor,
                pillText
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                description,
                modifier = Modifier.weight(1f),
                color = Muted,
                style = SupportingTextStyle
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (granted) "Manage" else actionLabel,
                modifier = Modifier
                    .clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
                    .clickable(onClick = onAction)
                    .height(UnscrollDimensions.PrimaryButtonHeight)
                    .padding(horizontal = 8.dp),
                color = Teal,
                style = SupportingTextStyle.copy(fontWeight = FontWeight.Medium)
            )
        }
    }
}

@Composable
internal fun SettingsActionRow(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = CardTitleStyle)
            Text(description, color = Muted, style = SupportingTextStyle)
        }
        TextButton(
        onClick = onAction,
        modifier = Modifier.height(UnscrollDimensions.PrimaryButtonHeight)
    ) { Text(actionLabel, style = SupportingTextStyle) }
    }
}

@Composable
internal fun SettingsControl(
    title: String,
    description: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 82.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Ink, style = CardTitleStyle)
            Text(description, color = Muted, style = SupportingTextStyle.copy(lineHeight = 16.sp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ValueButton("−", canDecrease, onDecrease)
            Box(Modifier.width(84.dp), contentAlignment = Alignment.Center) {
                Text(
                    value,
                    color = Teal,
                    style = SupportingTextStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
                    maxLines = 1
                )
            }
            ValueButton("+", canIncrease, onIncrease)
        }
    }
}

@Composable
private fun ValueButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(UnscrollDimensions.PrimaryButtonHeight)
            .clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
            .background(if (enabled) PrimaryActionBlueTint else Track)
            .border(1.dp, SubtleBorder, RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
            .clickable(
                enabled = enabled,
                onClickLabel = if (label == "+") "Increase setting" else "Decrease setting",
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (enabled) PrimaryActionBlue else Muted, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().padding(horizontal = 11.dp).height(0.5.dp).background(Outline.copy(alpha = 0.35f)))
}
