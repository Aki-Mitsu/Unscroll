package app.unscroll.ui.dashboard

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import app.unscroll.data.local.preferences.AlertPreferences
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.CardTitleStyle
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.UnscrollDimensions
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class ImpactApp(val name: String, val key: String, val color: Color)
private data class ImpactUsage(
    val app: ImpactApp,
    val monitored: Boolean,
    val installed: Boolean?,
    val bytes: Long?
)
private enum class UsageNetwork { WIFI, MOBILE, NONE }

private val impactApps = listOf(
    ImpactApp("TikTok", BudgetConfig.TIKTOK, monitoredAppAccent(BudgetConfig.TIKTOK)),
    ImpactApp("Instagram", BudgetConfig.INSTAGRAM, monitoredAppAccent(BudgetConfig.INSTAGRAM)),
    ImpactApp("Facebook", BudgetConfig.FACEBOOK, monitoredAppAccent(BudgetConfig.FACEBOOK))
)

@Composable
internal fun DoomscrollImpactCard(
    snapshot: UsageSnapshot?,
    monitoredAppKeys: Set<String>,
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionCounting: Boolean,
    sessionMinutes: Int
) {
    val context = LocalContext.current
    val enabledInterventionMinutes = remember(context) {
        listOf(
            15 to AlertPreferences.GENTLE_REMINDER,
            25 to AlertPreferences.FOCUS_ALARM,
            35 to AlertPreferences.BREAK_PROMPT
        ).filter { (_, stage) -> AlertPreferences.enabled(context, stage) }
            .map { it.first }
            .toSet()
    }
    var activeNetwork by remember { mutableStateOf(readActiveNetwork(context)) }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun refresh() { activeNetwork = readActiveNetwork(context) }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refresh()
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = refresh()
            override fun onLost(network: Network) = refresh()
        }
        try {
            refresh()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                manager.registerDefaultNetworkCallback(callback)
            } else {
                manager.registerNetworkCallback(
                    NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(),
                    callback
                )
            }
        } catch (_: SecurityException) {
            activeNetwork = UsageNetwork.NONE
        }
        onDispose { runCatching { manager.unregisterNetworkCallback(callback) } }
    }

    UsageImpactCard(
        badge = when (activeNetwork) {
            UsageNetwork.WIFI -> "WI-FI · TODAY"
            UsageNetwork.MOBILE -> "CELLULAR · TODAY"
            UsageNetwork.NONE -> "NO CONNECTION"
        },
        networkLabel = when (activeNetwork) {
            UsageNetwork.WIFI -> "Wi-Fi"
            UsageNetwork.MOBILE -> "Cellular data"
            UsageNetwork.NONE -> null
        },
        snapshot = snapshot,
        monitoredAppKeys = monitoredAppKeys,
        network = activeNetwork,
        monitoring = monitoring,
        sessionActive = sessionActive,
        sessionCounting = sessionCounting,
        sessionMinutes = sessionMinutes,
        enabledInterventionMinutes = enabledInterventionMinutes
    )
}

private fun readActiveNetwork(context: Context): UsageNetwork {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return UsageNetwork.NONE
    val capabilities = manager.activeNetwork?.let(manager::getNetworkCapabilities)
        ?: return UsageNetwork.NONE
    return when {
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> UsageNetwork.WIFI
        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> UsageNetwork.MOBILE
        else -> UsageNetwork.NONE
    }
}

@Composable
private fun UsageImpactCard(
    badge: String,
    networkLabel: String?,
    snapshot: UsageSnapshot?,
    monitoredAppKeys: Set<String>,
    network: UsageNetwork,
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionCounting: Boolean,
    sessionMinutes: Int,
    enabledInterventionMinutes: Set<Int>
) {
    val usageLive = monitoring && sessionCounting
    val appUsages = impactApps.map { app ->
        val monitored = app.key in monitoredAppKeys
        val reading = if (monitored) snapshot?.apps?.firstOrNull { it.key == app.key } else null
        val bytes = if (usageLive) {
            when (network) {
                UsageNetwork.WIFI -> reading?.wifiBytes
                UsageNetwork.MOBILE -> reading?.mobileBytes
                UsageNetwork.NONE -> null
            }
        } else null
        ImpactUsage(app, monitored, reading?.installed, bytes?.takeIf { it >= 0L })
    }
    val selectedUsages = appUsages.filter { it.monitored }
    val hasCompleteTotal = usageLive && network != UsageNetwork.NONE && snapshot != null &&
        selectedUsages.isNotEmpty() && selectedUsages.all { it.installed == false || it.bytes != null }
    val totalBytes = if (hasCompleteTotal) selectedUsages.sumOf { it.bytes ?: 0L } else null
    val totalLabel = totalBytes?.let(::formatUsage) ?: "N/A"

    Column(
        Modifier.fillMaxWidth().clip(UnscrollDimensions.SummaryCardShape).background(CardSurface)
            .border(1.dp, SubtleBorder, UnscrollDimensions.SummaryCardShape)
            .padding(UnscrollDimensions.CardContentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ImpactGlyph()
                Text("Doomscroll Impact", color = Ink, style = CardTitleStyle)
            }
            Surface(color = HomeBlueTint, shape = CircleShape) {
                Text(
                    badge, color = HomeBlue,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }
        }

        Box(Modifier.size(154.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(144.dp)) {
                val stroke = 13.dp.toPx()
                drawArc(HomeBlueTint, -90f, 360f, false, style = Stroke(width = stroke))
                val chartUsages = selectedUsages.filter { (it.bytes ?: 0L) > 0L }
                if (totalBytes != null && totalBytes > 0L) {
                    var startAngle = -90f
                    chartUsages.forEach { usage ->
                        val sweep = (usage.bytes!!.toDouble() / totalBytes.toDouble() * 360.0).toFloat()
                        if (sweep > 0f) {
                            drawArc(
                                color = usage.app.color,
                                startAngle = startAngle + 1.5f,
                                sweepAngle = (sweep - 3f).coerceAtLeast(0f),
                                useCenter = false,
                                style = Stroke(width = stroke)
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.semantics {
                    contentDescription = when {
                        !monitoring -> "Network usage is hidden while monitoring is off"
                        !sessionCounting -> "Waiting for monitored app activity"
                        totalBytes == null -> "Today's ${networkLabel ?: "network"} usage unavailable"
                        else -> "Today's ${networkLabel ?: "network"} usage: $totalLabel"
                    }
                }
            ) {
                Text(
                    "TOTAL TODAY", color = Muted,
                    style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.7.sp)
                )
                Text(
                    totalLabel, color = Ink,
                    fontSize = if (totalLabel.length > 7) 25.sp else 34.sp,
                    fontWeight = FontWeight.Bold, lineHeight = 38.sp
                )
                Text(
                    when {
                        !monitoring -> "Monitoring off"
                        !sessionCounting -> "Waiting for app use"
                        else -> networkLabel ?: "No network"
                    },
                    color = Muted,
                    style = SmallLabelStyle
                )
            }
        }

        if (monitoring) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                appUsages.sortedByDescending { it.bytes ?: Long.MIN_VALUE }
                    .forEach { usage -> ImpactUsageRow(usage, monitoring, sessionCounting) }
            }
        }
        InterventionTimeline(
            monitoring = monitoring,
            sessionActive = sessionActive,
            sessionCounting = sessionCounting,
            sessionMinutes = sessionMinutes,
            enabledMinutes = enabledInterventionMinutes
        )
    }
}

@Composable
private fun ImpactUsageRow(usage: ImpactUsage, monitoring: Boolean, sessionCounting: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(usage.app.color))
        Text(usage.app.name, color = Ink, style = SmallLabelStyle, modifier = Modifier.weight(1f))
        val amount = when {
            !usage.monitored -> "Off"
            usage.installed == false -> "Not installed"
            !monitoring -> "Monitoring off"
            !sessionCounting -> "0 KB"
            usage.bytes != null -> formatUsage(usage.bytes)
            else -> "Unavailable"
        }
        Text(amount, color = if (usage.monitored) Ink else Muted, style = SmallLabelStyle.copy(fontWeight = FontWeight.Medium))
    }
}
