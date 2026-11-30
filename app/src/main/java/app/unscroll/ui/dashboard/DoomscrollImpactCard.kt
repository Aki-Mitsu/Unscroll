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
import androidx.compose.foundation.layout.width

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
import androidx.compose.ui.text.style.TextAlign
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
        badge = if (monitoring) "MONITORING ON" else "MONITORING OFF",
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

        CircularInterventionTimer(
            monitoring = monitoring,
            sessionActive = sessionActive,
            sessionCounting = sessionCounting,
            sessionMinutes = sessionMinutes,
            enabledMinutes = enabledInterventionMinutes
        )
    }
}

@Composable
private fun CircularInterventionTimer(
    monitoring: Boolean,
    sessionActive: Boolean,
    sessionCounting: Boolean,
    sessionMinutes: Int,
    enabledMinutes: Set<Int>
) {
    val elapsedMinutes = if (monitoring && sessionActive) sessionMinutes.coerceAtLeast(0) else 0
    val stages = enabledMinutes.sorted()
    val nextStage = stages.firstOrNull { it > elapsedMinutes }
    val stageProgress = stages.mapIndexed { index, targetMinute ->
        val startMinute = stages.getOrNull(index - 1) ?: 0
        ((elapsedMinutes - startMinute).toFloat() / (targetMinute - startMinute))
            .coerceIn(0f, 1f)
    }
    val animatedProgress = stageProgress.mapIndexed { index, progress ->
        androidx.compose.animation.core.animateFloatAsState(
            if (monitoring) progress else 0f,
            label = "circular intervention stage ${index + 1}"
        )
    }
    val status = when {
        !monitoring -> "Monitoring off"
        stages.isEmpty() -> "No reminders enabled"
        !sessionActive -> "Waiting for a session"
        !sessionCounting -> "Paused · waiting for app activity"
        nextStage != null -> "Next reminder at $nextStage min"
        else -> "All reminder stages reached"
    }

    val timerDescription = when {
        !monitoring -> "unavailable"
        !sessionActive -> "not started"
        else -> "$elapsedMinutes minutes"
    }
    Box(
        Modifier.size(186.dp).semantics {
            contentDescription = "Intervention timer $timerDescription. $status"
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(176.dp)) {
            val stroke = 14.dp.toPx()
            val gapDegrees = 8f
            if (stages.isEmpty()) {
                drawArc(HomeBlueTint, -90f, 360f, false, style = Stroke(width = stroke))
            } else {
                val segmentSweep = (360f - gapDegrees * stages.size) / stages.size
                stages.indices.forEach { index ->
                    val startAngle = -90f + gapDegrees / 2f + index * (segmentSweep + gapDegrees)
                    drawArc(HomeBlueTint, startAngle, segmentSweep, false, style = Stroke(width = stroke))
                    val progress = animatedProgress[index].value
                    if (progress > 0f) {
                        drawArc(HomeBlue, startAngle, segmentSweep * progress, false, style = Stroke(width = stroke))
                    }
                }
            }
        }
        Column(
            modifier = Modifier.width(126.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                "INTERVENTION TIMER",
                color = Muted,
                style = SmallLabelStyle.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.1.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
            Text(
                if (monitoring && sessionActive) "$elapsedMinutes" else "N/A",
                color = Ink,
                fontSize = if (monitoring && sessionActive) 34.sp else 30.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 38.sp
            )
            if (monitoring && sessionActive) Text("min", color = Muted, style = SmallLabelStyle)
            Text(
                status,
                color = Muted,
                style = SmallLabelStyle.copy(fontSize = 10.sp, lineHeight = 12.sp),
                textAlign = TextAlign.Center,
                maxLines = 2,
                softWrap = true
            )
        }
    }
}
