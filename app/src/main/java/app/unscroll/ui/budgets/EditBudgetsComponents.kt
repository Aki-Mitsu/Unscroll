package app.unscroll.ui.budgets

import app.unscroll.domain.budgets.BudgetConfig
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val EditScreenCanvas = Color(0xFFF9F7FF)
private val EditBlue = Color(0xFF064BCB)
private val EditBlueTint = Color(0xFFE7EAFE)
private val EditCard = Color.White
private val EditMuted = Color(0xFF535B70)
private val EditMint = Color(0xFF67E5D7)
private val EditAmber = Color(0xFFFFB84D)
private val EditTrack = Color(0xFFE9EBFF)

@Composable
internal fun EditBudgetsHeader(onBack: () -> Unit, onProfile: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(EditScreenCanvas).padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onBack)
                    .semantics { contentDescription = "Back to Budgets" },
                contentAlignment = Alignment.Center
            ) { BackArrow() }
            Text("Edit Budgets", color = BudgetInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(EditBlue).clickable(onClick = onProfile)
                .semantics { contentDescription = "Open Settings" },
            contentAlignment = Alignment.Center
        ) {
            Text("♙", color = Color.White, fontSize = 22.sp)
        }
    }
}

@Composable
private fun BackArrow() {
    Canvas(Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(BudgetInk, Offset(size.width * .8f, size.height * .5f), Offset(size.width * .2f, size.height * .5f), stroke, cap = StrokeCap.Round)
        drawLine(BudgetInk, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .48f, size.height * .22f), stroke, cap = StrokeCap.Round)
        drawLine(BudgetInk, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .48f, size.height * .78f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
internal fun ThresholdInfoCard() {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFF0F1FF)).padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(EditBlueTint), contentAlignment = Alignment.Center) {
            Text("☷", color = EditBlue, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Adjust Daily Data Thresholds", color = BudgetInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Set daily byte limits for each monitored application. These budgets are saved locally; they do not currently trigger alerts or block app use.",
                color = EditMuted,
                fontSize = 13.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
internal fun CombinedCapCard(config: BudgetConfig, monitoringEnabled: Boolean) {
    val total = config.totalDailyCapMb
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Color(0xFFDDE4FF)).padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("◷", color = EditBlue, fontSize = 20.sp)
            Text("  Combined Data Cap", color = BudgetInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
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
        Row(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape)) {
            Box(Modifier.weight(config.tiktokDailyMb.toFloat()).fillMaxHeight().background(EditBlue))
            Box(Modifier.weight(config.instagramDailyMb.toFloat()).fillMaxHeight().background(EditMint))
            Box(Modifier.weight(config.facebookDailyMb.toFloat()).fillMaxHeight().background(EditAmber))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            LegendDot("TikTok", EditBlue)
            LegendDot("Instagram", Color(0xFF12BFAE))
            LegendDot("Facebook", EditAmber)
        }
        Text(
            if (monitoringEnabled) {
                "These saved limits are each app's daily mobile data budget. Monitoring continues independently."
            } else {
                "These saved limits are each app's daily mobile data budget. Saving won't start monitoring."
            },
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
        "TikTok" -> "≈1h 20m high-res video streaming*"
        "Instagram" -> "≈45m reels & feed browsing*"
        else -> "≈40m feed & video streaming*"
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(EditCard).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(11.dp)).background(EditBlueTint), contentAlignment = Alignment.Center) {
                Text(
                    when (name) { "TikTok" -> "▷"; "Instagram" -> "◎"; else -> "f" },
                    color = BudgetInk,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Column(Modifier.weight(1f).padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name, color = BudgetInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("●  Included in budgets", color = Color(0xFF087569), fontSize = 11.sp)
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
                modifier = Modifier.weight(1f).semantics { contentDescription = "$name daily allocation" },
                colors = SliderDefaults.colors(
                    thumbColor = EditBlue,
                    activeTrackColor = EditBlue,
                    inactiveTrackColor = EditTrack
                )
            )
            StepControl("+", valueMb < BudgetConfig.MAX_APP_CAP_MB) {
                onValueChange((valueMb + stepMb).coerceAtMost(BudgetConfig.MAX_APP_CAP_MB))
            }
        }
        Surface(color = Color(0xFFF0F1FF), shape = RoundedCornerShape(11.dp)) {
            Text(details, color = BudgetInk, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(10.dp))
        }
    }
}

@Composable
private fun StepControl(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(RoundedCornerShape(10.dp))
            .background(if (enabled) EditBlueTint else EditTrack)
            .clickable(enabled = enabled, onClick = onClick)
            .semantics { contentDescription = if (label == "+") "Increase allocation" else "Decrease allocation" },
        contentAlignment = Alignment.Center
    ) { Text(label, color = EditBlue, fontSize = 22.sp, fontWeight = FontWeight.Medium) }
}

@Composable
internal fun QuickBalancePresets(
    presets: List<Pair<String, Int>>,
    selectedTotalMb: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Quick Balance Presets", color = BudgetInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            presets.forEach { (label, total) ->
                val selected = selectedTotalMb == total
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(24.dp))
                        .background(if (selected) Color(0xFFDDE4FF) else EditBlueTint)
                        .clickable { onSelect(total) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(label, color = BudgetInk, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                    Text("(${toGb(total)})", color = BudgetInk, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
internal fun SaveAndCancelActions(canSave: Boolean, onSave: () -> Unit, onCancel: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Button(
            onClick = onSave,
            enabled = canSave,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(11.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EditBlue, contentColor = Color.White)
        ) {
            Text("✓  Save Changes", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp)).background(EditBlueTint)
                .clickable(onClick = onCancel).padding(vertical = 17.dp),
            contentAlignment = Alignment.Center
        ) { Text("Cancel", color = BudgetInk, fontSize = 15.sp, fontWeight = FontWeight.Medium) }
    }
}

@Composable
internal fun EditBudgetPrivacyFooter() {
    Text(
        "Saved locally in SharedPreferences; budget settings aren't sent to Unscroll servers. Time figures are illustrative, not measured by Unscroll.",
        color = EditMuted,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    )
}

private fun toGb(mb: Int): String =
    String.format(Locale.getDefault(), "%.1f GB", mb / 1000f)
