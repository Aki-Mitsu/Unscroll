package app.unscroll.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Shared layout measurements for gradual adoption across Home, Budgets, and Settings.
 * These tokens are definitions only; existing screens keep their current measurements
 * until a later, screen-by-screen refinement uses them.
 */
object UnscrollDimensions {
    val ScreenHorizontalMargin = 16.dp
    val HeaderHorizontalPadding = 16.dp
    val HeaderVerticalPadding = 8.dp
    val HeaderBrandMarkSize = 36.dp
    val HeaderBrandCornerRadius = 10.dp
    val HeaderActionSize = 36.dp
    val HeaderIconSize = 18.dp
    val HeaderContentSpacing = 8.dp
    val StandardCardCornerRadius = 16.dp
    val SummaryCardCornerRadius = 20.dp
    val CardContentPadding = 16.dp
    val SectionSpacing = 16.dp
    val StandardIconSize = 24.dp
    val IconContainerSize = 40.dp
    val IconContainerCornerRadius = 12.dp
    val PrimaryButtonHeight = 48.dp
    val SecondaryButtonHeight = 44.dp
    val ControlCornerRadius = 12.dp

    val StandardCardShape = RoundedCornerShape(StandardCardCornerRadius)
    val SummaryCardShape = RoundedCornerShape(SummaryCardCornerRadius)
    val IconContainerShape = RoundedCornerShape(IconContainerCornerRadius)
}
