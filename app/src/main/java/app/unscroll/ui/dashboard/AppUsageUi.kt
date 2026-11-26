package app.unscroll.ui.dashboard

import app.unscroll.ui.theme.Teal
import androidx.compose.ui.graphics.Color

internal data class AppUsage(
    val name: String,
    val icon: String,
    val status: String,
    val all: String,
    val mobile: String,
    val wifi: String,
    val allTime: String,
    val mobileTime: String,
    val wifiTime: String,
    val allProgress: Float,
    val mobileProgress: Float,
    val wifiProgress: Float,
    val tint: Color = Teal
)
