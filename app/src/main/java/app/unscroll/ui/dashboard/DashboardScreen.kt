package app.unscroll.ui.dashboard

import app.unscroll.ui.budgets.BudgetsScreen
import app.unscroll.ui.budgets.EditBudgetsScreen
import app.unscroll.data.local.preferences.SettingsPreferences
import app.unscroll.data.local.preferences.BudgetPreferences
import app.unscroll.domain.budgets.BudgetConfig
import app.unscroll.ui.settings.SettingsScreen
import app.unscroll.ui.settings.SettingsHeader
import app.unscroll.ui.theme.*
import app.unscroll.data.network.NetworkUsageRepository
import app.unscroll.data.network.UsageSnapshot
import app.unscroll.data.local.preferences.MonitoringPreferences
import app.unscroll.data.local.preferences.MonitoredAppsPreferences
import app.unscroll.data.local.preferences.OnboardingPreferences
import app.unscroll.alerts.SessionAlertNotifier
import app.unscroll.ui.alerts.InterventionStage
import app.unscroll.ui.alerts.InterventionPresentation
import app.unscroll.ui.alerts.FrictionAlarmScreen
import app.unscroll.ui.alerts.FullBreakScreen
import app.unscroll.MainActivity
import app.unscroll.ui.onboarding.UsageAccessOnboardingScreen
import app.unscroll.monitoring.UsageMonitoringService
import app.unscroll.monitoring.SessionDiagnostics
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.Build
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import java.util.concurrent.Executors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
@Composable
internal fun Dashboard() {
    val context = LocalContext.current
    var detectionConfig by remember { mutableStateOf(SettingsPreferences.load(context)) }
    var budgetConfig by remember { mutableStateOf(BudgetPreferences.load(context)) }
    var monitoredAppKeys by remember { mutableStateOf(MonitoredAppsPreferences.enabledKeys(context)) }
    var usageSnapshot by remember { mutableStateOf<UsageSnapshot?>(null) }
    var usageMessage by remember { mutableStateOf("Checking Android network totals…") }
    var monitoringStatus by remember { mutableStateOf(MonitoringPreferences.status(context)) }
    var monitoring by remember { mutableStateOf(isMonitoringServiceForeground(context)) }
    var sessionMinutes by remember { mutableIntStateOf(MonitoringPreferences.sessionMinutes(context)) }
    var sessionActive by remember { mutableStateOf(MonitoringPreferences.isActive(context)) }
    var refreshingUsage by remember { mutableStateOf(false) }
    var showUsageOnboarding by remember {
        mutableStateOf(
            !NetworkUsageRepository.hasUsageAccess(context) &&
                !OnboardingPreferences.hasSeenUsageAccess(context)
        )
    }
    var showBreakIntervention by remember { mutableStateOf(false) }
    var activeIntervention by remember { mutableStateOf<InterventionPresentation?>(null) }
    var selectedNav by remember { mutableIntStateOf(0) }
    val mainActivity = context as? MainActivity
    val launchIntent = mainActivity?.launchIntent

    LaunchedEffect(launchIntent) {
        val incoming = launchIntent ?: return@LaunchedEffect
        val stage = InterventionStage.fromId(
            incoming.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE)
        )
        val legacyBreakIntent = incoming.getBooleanExtra(
            SessionAlertNotifier.EXTRA_SHOW_BREAK_INTERVENTION,
            false
        )
        val routedStage = stage ?: if (legacyBreakIntent) InterventionStage.FULL_BREAK else null
        if (routedStage == InterventionStage.GENTLE_REMINDER) {
            selectedNav = 0
        } else if (routedStage != null) {
            val testPreview = incoming.getBooleanExtra(SessionAlertNotifier.EXTRA_TEST_PREVIEW, false)
            activeIntervention = if (testPreview) {
                InterventionPresentation.preview(routedStage)
            } else {
                InterventionPresentation(
                    stage = routedStage,
                    testPreview = false,
                    sessionDurationMillis = MonitoringPreferences.sessionMinutes(context)
                        .takeIf { it > 0 }?.times(60_000L)
                )
            }
        }
        mainActivity.consumeLaunchIntent(incoming)
    }

    BackHandler(enabled = activeIntervention != null) {
        activeIntervention = null
    }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var showEditBudgets by remember { mutableStateOf(false) }
    val executor = remember { Executors.newSingleThreadExecutor() }

    fun reconcileMonitoringState(refreshStatus: Boolean = false) {
        val wasRunning = monitoring
        val serviceRunning = isMonitoringServiceForeground(context)
        val savedRunning = MonitoringPreferences.isRunning(context)
        val stateChanged = wasRunning != serviceRunning || savedRunning != serviceRunning
        if (savedRunning != serviceRunning) {
            MonitoringPreferences.setRunning(context, serviceRunning)
        }
        monitoring = serviceRunning
        if (refreshStatus || stateChanged) {
            monitoringStatus = MonitoringPreferences.status(context).ifBlank {
                if (serviceRunning) "Monitoring is active." else "Monitoring is stopped."
            }
        }
    }

    fun refreshUsage() {
        if (refreshingUsage) return
        if (!NetworkUsageRepository.hasUsageAccess(context)) {
            usageSnapshot = null
            usageMessage = "Usage Access is required"
            return
        }
        refreshingUsage = true
        usageMessage = "Loading today's readings…"
        executor.execute {
            val result = runCatching { NetworkUsageRepository.queryToday(context) }
            Handler(Looper.getMainLooper()).post {
                val snapshot = result.getOrNull()
                usageSnapshot = snapshot
                usageMessage = when {
                    snapshot == null -> "Check Usage Access and this phone's network statistics support"
                    snapshot.apps.isEmpty() -> "No apps selected. Turn one on in Settings to monitor usage."
                    !snapshot.hasInstalledApps -> "Install TikTok, Instagram, or Facebook to read usage"
                    !snapshot.mobileAvailable || !snapshot.wifiAvailable ->
                        "Some network totals aren't available on this phone"
                    else -> "Mobile totals combine all SIMs; compare the same SIM and day in Android Settings"
                }
                refreshingUsage = false
            }
        }
    }

    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        reconcileMonitoringState(refreshStatus = true)
        val serviceStateHandler = Handler(Looper.getMainLooper())
        val serviceStatePoll = object : Runnable {
            override fun run() {
                reconcileMonitoringState()
                if (lifecycleOwner?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.RESUMED) == true) {
                    serviceStateHandler.postDelayed(this, SERVICE_STATE_POLL_INTERVAL_MS)
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                detectionConfig = SettingsPreferences.load(context)
                budgetConfig = BudgetPreferences.load(context)
                monitoredAppKeys = MonitoredAppsPreferences.enabledKeys(context)
                reconcileMonitoringState(refreshStatus = true)
                sessionMinutes = MonitoringPreferences.sessionMinutes(context)
                sessionActive = MonitoringPreferences.isActive(context)
                SessionDiagnostics.log(
                    context,
                    "dashboard state source=on_resume sessionActive=$sessionActive sessionMinutes=$sessionMinutes"
                )
                refreshUsage()
                serviceStateHandler.removeCallbacks(serviceStatePoll)
                serviceStateHandler.post(serviceStatePoll)
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                serviceStateHandler.removeCallbacks(serviceStatePoll)
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            serviceStateHandler.removeCallbacks(serviceStatePoll)
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }
    DisposableEffect(context, executor) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                reconcileMonitoringState(refreshStatus = true)
                sessionMinutes = MonitoringPreferences.sessionMinutes(context)
                sessionActive = MonitoringPreferences.isActive(context)
                SessionDiagnostics.log(
                    context,
                    "dashboard state source=sample_broadcast sessionActive=$sessionActive sessionMinutes=$sessionMinutes"
                )
                if (intent?.action == UsageMonitoringService.ACTION_SAMPLE_UPDATED) refreshUsage()
            }
        }
        val filter = IntentFilter().apply {
            addAction(UsageMonitoringService.ACTION_SAMPLE_UPDATED)
            addAction(UsageMonitoringService.ACTION_MONITORING_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
            executor.shutdownNow()
        }
    }

    fun toggleMonitoring() {
        val start = !monitoring
        if (start && !NetworkUsageRepository.hasUsageAccess(context)) {
            selectedNav = 2
            return
        }
        val intent = Intent(context, UsageMonitoringService::class.java)
            .setAction(if (start) UsageMonitoringService.ACTION_START else UsageMonitoringService.ACTION_STOP)
        runCatching {
            if (start && Build.VERSION.SDK_INT >= 26) ContextCompat.startForegroundService(context, intent)
            else context.startService(intent)
        }.onSuccess {
            monitoringStatus = if (start) "Starting monitoring…" else "Stopping monitoring…"
        }.onFailure {
            reconcileMonitoringState(refreshStatus = true)
            monitoringStatus = "Monitoring could not start. Check notification permission and Android Settings."
        }
    }

    if (showUsageOnboarding) {
        UsageAccessOnboardingScreen(
            modifier = Modifier.fillMaxSize().padding(WindowInsets.systemBars.asPaddingValues()),
            onSkip = {
                OnboardingPreferences.markUsageAccessSeen(context)
                showUsageOnboarding = false
            },
            onContinue = {
                OnboardingPreferences.markUsageAccessSeen(context)
                showUsageOnboarding = false
            }
        )
        return
    }

    Box(
        Modifier.fillMaxSize().background(Canvas),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier.fillMaxWidth().widthIn(max = 448.dp).fillMaxHeight()
                .background(Canvas)
                .padding(WindowInsets.systemBars.asPaddingValues())
        ) {
            if (activeIntervention == null) {
                when (selectedNav) {
                    0 -> HomeHeader(onOpenSettings = { selectedNav = 2 })
                    1 -> Unit // BudgetsScreen renders its own reference-specific header.
                    else -> SettingsHeader()
                }
            }
            val intervention = activeIntervention
            if (intervention != null) {
                when (intervention.stage) {
                    InterventionStage.GENTLE_REMINDER -> Unit
                    InterventionStage.FRICTION_ALARM -> FrictionAlarmScreen(
                        modifier = Modifier.weight(1f),
                        presentation = intervention,
                        onTakePause = { showBreakIntervention = true },
                        onSnooze = {
                            val scheduled = SessionAlertNotifier.scheduleSnooze(
                                context,
                                intervention.stage,
                                intervention.testPreview
                            )
                            if (scheduled) Toast.makeText(
                                context,
                                "Snoozed for about 5 minutes. Android may delay delivery.",
                                Toast.LENGTH_LONG
                            ).show()
                            scheduled
                        },
                        onDismiss = { activeIntervention = null }
                    )
                    InterventionStage.FULL_BREAK -> FullBreakScreen(
                        modifier = Modifier.weight(1f),
                        presentation = intervention,
                        onSnooze = {
                            val scheduled = SessionAlertNotifier.scheduleSnooze(
                                context,
                                intervention.stage,
                                intervention.testPreview
                            )
                            if (scheduled) Toast.makeText(
                                context,
                                "Snoozed for about 5 minutes. Android may delay delivery.",
                                Toast.LENGTH_LONG
                            ).show()
                            scheduled
                        },
                        onDismiss = { activeIntervention = null }
                    )
                }
            } else when (selectedNav) {
                1 -> if (showEditBudgets) {
                    EditBudgetsScreen(
                        modifier = Modifier.weight(1f),
                        config = budgetConfig,
                        monitoringEnabled = monitoring,
                        onSave = { updated ->
                            budgetConfig = updated
                            BudgetPreferences.save(context, updated)
                            showEditBudgets = false
                        },
                        onCancel = { showEditBudgets = false },
                        onOpenSettings = {
                            showEditBudgets = false
                            selectedNav = 2
                        }
                    )
                } else {
                    BudgetsScreen(
                        modifier = Modifier.weight(1f),
                        config = budgetConfig,
                        monitoredAppKeys = monitoredAppKeys,
                        usage = usageSnapshot,
                        refreshingUsage = refreshingUsage,
                        monitoringEnabled = monitoring,
                        monitoringStatus = monitoringStatus,
                        onRefreshUsage = ::refreshUsage,
                        onOpenSettings = { selectedNav = 2 },
                        onEditBudgets = { showEditBudgets = true }
                    )
                }
                
                2 -> SettingsScreen(
                    modifier = Modifier.weight(1f),
                    config = detectionConfig,
                    monitoring = monitoring,
                    monitoringStatus = monitoringStatus,
                    sessionActive = sessionActive,
                    sessionMinutes = sessionMinutes,
                    onToggleMonitoring = ::toggleMonitoring,
                    onConfigChange = { updated ->
                        detectionConfig = updated
                        SettingsPreferences.save(context, updated)
                    },
                    onMonitoredAppsChange = { keys ->
                        monitoredAppKeys = keys
                        refreshUsage()
                    },
                    onTestIntervention = { stage ->
                        if (stage == InterventionStage.GENTLE_REMINDER) {
                            if (!SessionAlertNotifier.showTestGentleReminder(context)) {
                                Toast.makeText(
                                    context,
                                    "Test reminder not delivered. Allow notifications and enable the Session reminders channel.",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(context, "Test reminder posted.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            activeIntervention = InterventionPresentation.preview(stage)
                        }
                    }
                )
                else -> HomeDashboardContent(
                    modifier = Modifier.weight(1f),
                    monitoring = monitoring,
                    monitoringStatus = monitoringStatus,
                    onToggleMonitoring = ::toggleMonitoring,
                    sessionMinutes = sessionMinutes,
                    sessionActive = sessionActive,
                    usageMessage = usageMessage,
                    refreshingUsage = refreshingUsage,
                    onRefreshUsage = ::refreshUsage,
                    hasUsageAccess = NetworkUsageRepository.hasUsageAccess(context),
                    onOpenSettings = { selectedNav = 2 },
                    onOpenBudgets = { selectedNav = 1 },
                    budgetConfig = budgetConfig,
                    monitoredAppKeys = monitoredAppKeys,
                    usageSnapshot = usageSnapshot,
                    selectedFilter = selectedFilter,
                    onFilter = { selectedFilter = it },
                    onTakeBreak = { showBreakIntervention = true }
                )
            }
            if (activeIntervention == null && !showEditBudgets) {
                BottomBar(selectedNav, onSelect = { selectedNav = it })
            }
        }
        if (showBreakIntervention) {
            BreakInterventionDialog(onDismiss = { showBreakIntervention = false })
        }
    }
}

private const val SERVICE_STATE_POLL_INTERVAL_MS = 2_000L

@Suppress("DEPRECATION")
private fun isMonitoringServiceForeground(context: Context): Boolean {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    return activityManager.getRunningServices(Int.MAX_VALUE).any { service ->
        service.service.className == UsageMonitoringService::class.java.name && service.foreground
    }
}

@Composable
private fun TopBar(paused: Boolean) {
    Row(
        Modifier.fillMaxWidth().background(Canvas)
            .drawBehind { drawLine(Outline, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width, size.height), 0.5.dp.toPx()) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Teal), contentAlignment = Alignment.Center) {
                Text("⌛", color = Color.White, fontSize = 20.sp)
            }
            Column {
                Text("Unscroll", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp)
                Text(
                    java.text.SimpleDateFormat("'Today, 'MMM d", java.util.Locale.getDefault()).format(java.util.Date()),
                    color = Muted, fontSize = 11.sp, lineHeight = 14.sp
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WifiNetworkLabel(paused)

        }
    }
}

@Composable
internal fun BellIcon(color: Color = Ink) {
    Canvas(Modifier.size(20.dp)) {
        val width = size.width
        val height = size.height
        val strokeWidth = 1.6.dp.toPx()
        val bell = Path().apply {
            moveTo(width * 0.2f, height * 0.72f)
            lineTo(width * 0.3f, height * 0.62f)
            lineTo(width * 0.3f, height * 0.44f)
            quadraticTo(width * 0.3f, height * 0.2f, width * 0.5f, height * 0.2f)
            quadraticTo(width * 0.7f, height * 0.2f, width * 0.7f, height * 0.44f)
            lineTo(width * 0.7f, height * 0.62f)
            lineTo(width * 0.8f, height * 0.72f)
        }
        drawPath(bell, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
        drawLine(color, androidx.compose.ui.geometry.Offset(width * 0.2f, height * 0.72f), androidx.compose.ui.geometry.Offset(width * 0.8f, height * 0.72f), strokeWidth, cap = StrokeCap.Round)
        drawLine(color, androidx.compose.ui.geometry.Offset(width * 0.43f, height * 0.82f), androidx.compose.ui.geometry.Offset(width * 0.57f, height * 0.82f), strokeWidth, cap = StrokeCap.Round)
    }
}
