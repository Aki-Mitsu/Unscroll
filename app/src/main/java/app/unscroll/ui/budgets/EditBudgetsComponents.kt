package app.unscroll.ui.budgets

import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.Track
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val EditScreenCanvas = Color(0xFFF9F7FF)
private val EditBlue = PrimaryActionBlue
private val EditBlueTint = PrimaryActionBlueTint
private val EditCard = Color.White
private val EditMuted = Color(0xFF535B70)
private val EditMint = Color(0xFF67E5D7)
private val EditAmber = Color(0xFFFFB84D)
private val EditTrack = Track

@Composable
internal fun EditBudgetsHeader(onBack: () -> Unit, onProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(EditScreenCanvas).padding(horizontal = 18.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .clickable(onClickLabel = "Back to Budgets", onClick = onBack)
                    .semantics { contentDescription = "Back to Budgets" },
                contentAlignment = Alignment.Center
            ) { EditBackGlyph() }
            Text("Edit Budgets", color = BudgetInk, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(EditBlue)
                .clickable(onClickLabel = "Open Settings", onClick = onProfile)
                .semantics { contentDescription = "Open Settings" },
            contentAlignment = Alignment.Center
        ) { SettingsGlyph("profile", Color.White, Modifier.size(19.dp)) }
    }
}

@Composable
internal fun ThresholdInfoCard() {
    Row(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(Color(0xFFF0F1FF))
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(EditBlueTint), contentAlignment = Alignment.Center) {
            ThresholdSlidersGlyph()
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Adjust Daily Data Thresholds", color = BudgetInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(
                "Set daily mobile data budgets for TikTok, Instagram, and Facebook. Get an alert as an app approaches or reaches its limit.",
                color = EditMuted,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
internal fun CombinedCapCard(config: BudgetConfig, monitoringEnabled: Boolean) {
    val total = config.totalDailyCapMb
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.SummaryCardShape).background(Color(0xFFDDE4FF))
            .border(1.dp, SubtleBorder, UnscrollDimensions.SummaryCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CombinedCapGlyph()
            Text("Combined Data Cap", color = BudgetInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f).padding(start = 8.dp))
            Surface(
                color = if (monitoringEnabled) EditMint else EditTrack,
                shape = CircleShape
            ) {
                Text(
                    if (monitoringEnabled) "Monitoring active" else "Monitoring off",
                    color = BudgetInk,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }
        }
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(total.toString(), color = BudgetInk, fontSize = 34.sp, fontWeight = FontWeight.Bold, lineHeight = 38.sp)
            Text("MB", color = BudgetInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
            Spacer(Modifier.weight(1f))
            Text("(${toGb(total)} / day)", color = BudgetInk, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        SegmentedAllocationBar(config)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LegendDot("TikTok", EditBlue)
            LegendDot("Instagram", Color(0xFF12BFAE))
            LegendDot("Facebook", EditAmber)
        }
        Text(
            "Each allocation is a daily mobile data budget. Wi-Fi usage is tracked separately and has no budget.",
            color = EditMuted,
            fontSize = 10.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, color = BudgetInk, fontSize = 10.sp)
    }
}

@Composable
internal fun AppAllocationCard(
    name: String,
    valueMb: Int,
    onValueChange: (Int) -> Unit,
    stepMb: Int
) {
    val details = when (name) {
        "TikTok" -> "Videos and live streams · mobile data only"
        "Instagram" -> "Reels, Stories and feed · mobile data only"
        else -> "Feed, groups and video · mobile data only"
    }
    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape).background(EditCard)
            .border(1.dp, SubtleBorder, UnscrollDimensions.StandardCardShape).padding(UnscrollDimensions.CardContentPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EditPlatformIcon(name, Modifier.size(42.dp))
            Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, color = BudgetInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Daily mobile data budget", color = EditMuted, fontSize = 10.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$valueMb MB", color = EditBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(toGb(valueMb), color = BudgetInk, fontSize = 11.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StepControl("−", valueMb > BudgetConfig.MIN_APP_CAP_MB) {
                onValueChange((valueMb - stepMb).coerceAtLeast(BudgetConfig.MIN_APP_CAP_MB))
            }
            Slider(
                value = valueMb.toFloat(),
                onValueChange = { onValueChange(it.toInt().coerceIn(BudgetConfig.MIN_APP_CAP_MB, BudgetConfig.MAX_APP_CAP_MB)) },
                valueRange = BudgetConfig.MIN_APP_CAP_MB.toFloat()..BudgetConfig.MAX_APP_CAP_MB.toFloat(),
                steps = (BudgetConfig.MAX_APP_CAP_MB - BudgetConfig.MIN_APP_CAP_MB) / stepMb - 1,
                modifier = Modifier.weight(1f).height(40.dp)
                    .drawBehind {
                        val thumbInset = 10.dp.toPx()
                        drawLine(
                            color = EditTrack,
                            start = androidx.compose.ui.geometry.Offset(thumbInset, size.height / 2),
                            end = androidx.compose.ui.geometry.Offset(size.width - thumbInset, size.height / 2),
                            strokeWidth = 8.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                    .drawWithContent {
                        drawContent()
                        val thumbRadius = 10.dp.toPx()
                        val start = thumbRadius
                        val end = size.width - thumbRadius
                        val progress = (valueMb - BudgetConfig.MIN_APP_CAP_MB).toFloat() /
                            (BudgetConfig.MAX_APP_CAP_MB - BudgetConfig.MIN_APP_CAP_MB)
                        drawCircle(
                            color = EditBlue,
                            radius = thumbRadius,
                            center = androidx.compose.ui.geometry.Offset(
                                x = start + (end - start) * progress,
                                y = size.height / 2
                            )
                        )
                    }
                    .semantics { contentDescription = "$name daily allocation" },
                colors = SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent
                )
            )
            StepControl("+", valueMb < BudgetConfig.MAX_APP_CAP_MB) {
                onValueChange((valueMb + stepMb).coerceAtMost(BudgetConfig.MAX_APP_CAP_MB))
            }
        }
        Surface(color = Color(0xFFF0F1FF), shape = RoundedCornerShape(12.dp), border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AllocationHintGlyph()
                Text(details, color = EditMuted, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StepControl(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(UnscrollDimensions.PrimaryButtonHeight).clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius))
            .background(if (enabled) EditBlueTint else EditTrack)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = if (label == "+") "Increase allocation" else "Decrease allocation" },
        contentAlignment = Alignment.Center
    ) { Text(label, color = if (enabled) EditBlue else EditMuted, fontSize = 22.sp, fontWeight = FontWeight.Medium) }
}

@Composable
internal fun SaveAndCancelActions(canSave: Boolean, onSave: () -> Unit, onCancel: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Button(
            onClick = onSave,
            enabled = canSave,
            modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
            shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
            colors = ButtonDefaults.buttonColors(containerColor = EditBlue, contentColor = Color.White)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                SaveCheckGlyph()
                Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(UnscrollDimensions.ControlCornerRadius)).background(EditBlueTint)
                .clickable(onClick = onCancel).padding(vertical = 17.dp),
            contentAlignment = Alignment.Center
        ) { Text("Cancel", color = BudgetInk, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
    }
}

private fun toGb(mb: Int): String =
    String.format(Locale.getDefault(), "%.1f GB", mb / 1000f)
