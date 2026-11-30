package app.unscroll.ui.dashboard

import app.unscroll.data.network.MonitoredAppUsage
import app.unscroll.ui.theme.Teal
import androidx.compose.ui.graphics.Color

internal data class AppUsage(
    val name: String,
    val budgetKey: String,
    val icon: String,
    val installed: Boolean,
    val mobileBytes: Long?,
    val wifiBytes: Long?,
    val tint: Color = Teal
) {
    val totalBytes: Long?
        get() = if (mobileBytes != null && wifiBytes != null) mobileBytes + wifiBytes else null
}

internal fun MonitoredAppUsage.toDisplay(icon: String, tint: Color = Teal, key: String): AppUsage =
    AppUsage(name, key, icon, installed, mobileBytes, wifiBytes, tint)

internal fun monitoredAppAccent(key: String): Color = when (key) {
    "tiktok" -> Color(0xFF06B6D4)
    "instagram" -> Color(0xFFEC4899)
    "facebook" -> Color(0xFF2563EB)
    else -> Teal
}

internal fun formatUsage(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L ->
        String.format(java.util.Locale.ROOT, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L ->
        String.format(java.util.Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024L ->
        String.format(java.util.Locale.ROOT, "%.0f KB", bytes / 1024.0)
    else -> "$bytes B"
}
