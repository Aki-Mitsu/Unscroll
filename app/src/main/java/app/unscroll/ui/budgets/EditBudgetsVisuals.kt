package app.unscroll.ui.budgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsAppGlyph
import app.unscroll.ui.theme.UnscrollDimensions
private val GlyphInk = app.unscroll.ui.theme.Ink
private val GlyphBlue = app.unscroll.ui.theme.PrimaryActionBlue
private val GlyphTeal = app.unscroll.ui.theme.Teal
private val GlyphMuted = app.unscroll.ui.theme.Muted

@Composable
internal fun EditBackGlyph() {
    Canvas(Modifier.size(22.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(GlyphInk, Offset(size.width * .82f, size.height * .5f), Offset(size.width * .2f, size.height * .5f), stroke, cap = StrokeCap.Round)
        drawLine(GlyphInk, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .48f, size.height * .22f), stroke, cap = StrokeCap.Round)
        drawLine(GlyphInk, Offset(size.width * .2f, size.height * .5f), Offset(size.width * .48f, size.height * .78f), stroke, cap = StrokeCap.Round)
    }
}



@Composable
internal fun ThresholdSlidersGlyph() {
    Canvas(Modifier.size(20.dp)) {
        val stroke = 1.7.dp.toPx()
        val left = size.width * .12f
        val right = size.width * .88f
        val rows = listOf(.25f to .62f, .5f to .35f, .75f to .72f)
        rows.forEach { (fractionY, knobX) ->
            val y = size.height * fractionY
            drawLine(GlyphBlue.copy(alpha = .72f), Offset(left, y), Offset(right, y), stroke, cap = StrokeCap.Round)
            drawCircle(GlyphBlue, radius = 2.3.dp.toPx(), center = Offset(size.width * knobX, y))
        }
    }
}

@Composable
internal fun CombinedCapGlyph() {
    Canvas(Modifier.size(19.dp)) {
        val stroke = 1.7.dp.toPx()
        val inset = stroke
        drawCircle(GlyphBlue, radius = size.minDimension * .44f, style = Stroke(stroke))
        drawLine(GlyphBlue, Offset(size.width * .5f, inset), Offset(size.width * .5f, size.height - inset), stroke)
        drawLine(GlyphBlue, Offset(size.width * .5f, size.height * .5f), Offset(size.width - inset, size.height * .5f), stroke)
    }
}

@Composable
internal fun AllocationHintGlyph() {
    Canvas(Modifier.size(15.dp)) {
        val stroke = 1.5.dp.toPx()
        drawCircle(app.unscroll.ui.dashboard.HomeAmber, radius = size.minDimension * .42f, style = Stroke(stroke))
        drawLine(app.unscroll.ui.dashboard.HomeAmber, Offset(size.width * .5f, size.height * .27f), Offset(size.width * .5f, size.height * .53f), stroke, cap = StrokeCap.Round)
        drawLine(app.unscroll.ui.dashboard.HomeAmber, Offset(size.width * .5f, size.height * .53f), Offset(size.width * .68f, size.height * .65f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
internal fun SaveCheckGlyph() {
    Canvas(Modifier.size(18.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(Color.White, Offset(size.width * .16f, size.height * .53f), Offset(size.width * .42f, size.height * .78f), stroke, cap = StrokeCap.Round)
        drawLine(Color.White, Offset(size.width * .42f, size.height * .78f), Offset(size.width * .86f, size.height * .22f), stroke, cap = StrokeCap.Round)
    }
}

@Composable
internal fun EditPlatformIcon(name: String, modifier: Modifier = Modifier) {
    val key = when (name) {
        "TikTok" -> BudgetConfig.TIKTOK
        "Instagram" -> BudgetConfig.INSTAGRAM
        else -> BudgetConfig.FACEBOOK
    }
    val tint = app.unscroll.ui.dashboard.monitoredAppAccent(key)
    Box(
        modifier.clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        SettingsAppGlyph(
            name,
            key,
            tint,
            Modifier.fillMaxSize().padding(3.dp).clip(RoundedCornerShape(8.dp))
        )
    }
}

@Composable
internal fun SegmentedAllocationBar(
    config: BudgetConfig,
    networkType: BudgetNetworkType = BudgetNetworkType.CELLULAR
) {
    val values = if (networkType == BudgetNetworkType.WIFI) {
        listOf(BudgetConfig.TIKTOK, BudgetConfig.INSTAGRAM, BudgetConfig.FACEBOOK)
            .map(config::wifiCapFor)
    } else {
        listOf(config.tiktokDailyMb, config.instagramDailyMb, config.facebookDailyMb)
    }
    val colors = listOf(
        app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.TIKTOK),
        app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.INSTAGRAM),
        app.unscroll.ui.dashboard.monitoredAppAccent(BudgetConfig.FACEBOOK)
    )
    val total = values.sum().coerceAtLeast(1)
    Canvas(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)) {
        val gap = 3.dp.toPx()
        val usableWidth = (size.width - gap * (values.size - 1)).coerceAtLeast(0f)
        var consumed = 0f
        values.forEachIndexed { index, value ->
            val segmentWidth = if (index == values.lastIndex) {
                (usableWidth - consumed).coerceAtLeast(0f)
            } else {
                usableWidth * value / total
            }
            drawRoundRect(
                color = colors[index],
                topLeft = Offset(consumed + index * gap, 0f),
                size = Size(segmentWidth, size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            consumed += segmentWidth
        }
    }
}

@Composable
internal fun EditBudgetPrivacyFooter() {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(18.dp)) {
            val stroke = 1.5.dp.toPx()
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * .5f, size.height * .08f)
                lineTo(size.width * .88f, size.height * .22f)
                lineTo(size.width * .82f, size.height * .62f)
                quadraticTo(size.width * .74f, size.height * .83f, size.width * .5f, size.height * .94f)
                quadraticTo(size.width * .26f, size.height * .83f, size.width * .18f, size.height * .62f)
                lineTo(size.width * .12f, size.height * .22f)
                close()
            }
            drawPath(path, GlyphTeal, style = Stroke(stroke))
            drawLine(GlyphTeal, Offset(size.width * .34f, size.height * .5f), Offset(size.width * .46f, size.height * .63f), stroke, cap = StrokeCap.Round)
            drawLine(GlyphTeal, Offset(size.width * .46f, size.height * .63f), Offset(size.width * .69f, size.height * .37f), stroke, cap = StrokeCap.Round)
        }
        Text(
            "Saved locally in SharedPreferences. Budget settings stay on this device.",
            color = GlyphMuted,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f).padding(horizontal = 14.dp)
        )
    }
}
