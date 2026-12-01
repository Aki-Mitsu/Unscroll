package app.unscroll.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.PositiveStatus
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun OnboardingStepHeader(
    title: String,
    step: Int,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier.fillMaxWidth().background(app.unscroll.ui.theme.Canvas)
    ) {
        Row(
            Modifier.fillMaxWidth().height(52.dp)
                .padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .clickable(onClickLabel = "Go to previous setup step", onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                BackArrowGlyph()
            }
            Text(
                title,
                modifier = Modifier.weight(1f).padding(start = 2.dp),
                color = Ink,
                style = AppBarTitleStyle
            )
            OnboardingBrandMark(36.dp)
        }

        Row(
            Modifier.fillMaxWidth()
                .padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin)
                .padding(top = 2.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier.clip(CircleShape).background(PrimaryActionBlueTint)
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SettingsGlyph("advanced", PrimaryActionBlue, Modifier.size(16.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    if (step == 1) "STEP 1 OF 2: PERMISSIONS" else "STEP 2 OF 2: CONFIGURATION",
                    color = Ink,
                    style = SmallLabelStyle.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .5.sp
                    )
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(7.dp).clip(CircleShape).background(
                        if (step == 1) PrimaryActionBlue else PositiveStatus
                    )
                )
                Box(
                    Modifier.size(7.dp).clip(CircleShape).background(
                        if (step == 2) PrimaryActionBlue else PrimaryActionBlue.copy(alpha = .2f)
                    )
                )
            }
        }
    }
}

@Composable
private fun BackArrowGlyph() {
    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
        val stroke = 2.dp.toPx()
        val start = androidx.compose.ui.geometry.Offset(size.width * .75f, size.height * .5f)
        val tip = androidx.compose.ui.geometry.Offset(size.width * .22f, size.height * .5f)
        val upper = androidx.compose.ui.geometry.Offset(size.width * .48f, size.height * .24f)
        val lower = androidx.compose.ui.geometry.Offset(size.width * .48f, size.height * .76f)
        drawLine(PrimaryActionBlue, start, tip, stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(PrimaryActionBlue, tip, upper, stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        drawLine(PrimaryActionBlue, tip, lower, stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
}
