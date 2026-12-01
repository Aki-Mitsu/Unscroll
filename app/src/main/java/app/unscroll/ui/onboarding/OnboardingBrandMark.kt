package app.unscroll.ui.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.unscroll.ui.settings.SettingsAppMark

/**
 * Reuses the same launcher brand mark shown in the Home and Settings headers.
 */
@Composable
internal fun OnboardingBrandMark(size: Dp = 44.dp) {
    SettingsAppMark(size)
}
