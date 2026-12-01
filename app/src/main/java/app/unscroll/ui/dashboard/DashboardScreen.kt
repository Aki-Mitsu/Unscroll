package app.unscroll.ui.dashboard

import app.unscroll.ui.budgets.BudgetsScreen
import app.unscroll.ui.budgets.BudgetNetworkType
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
import app.unscroll.alerts.GuidedDemoNotifications
import app.unscroll.alerts.GuidedDemoSession
import app.unscroll.alerts.GuidedDemoSessionState
import app.unscroll.ui.alerts.InterventionStage
import app.unscroll.ui.alerts.InterventionPresentation
import app.unscroll.ui.alerts.GuidedDemoTimeline
import app.unscroll.ui.alerts.InterventionIntent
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
import androidx.compose.runtime.mutableLongStateOf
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
    var budgetUpdatedAtMillis by remember { mutableStateOf(BudgetPreferences.lastUpdatedAtMillis(context)) }
    var monitoredAppKeys by remember { mutableStateOf(MonitoredAppsPreferences.enabledKeys(context)) }
    var usageSnapshot by remember { mutableStateOf<UsageSnapshot?>(null) }
    var monitoringStatus by remember { mutableStateOf(MonitoringPreferences.status(context)) }
    var monitoring by remember { mutableStateOf(isMonitoringServiceForeground(context)) }
    var sessionMinutes by remember { mutableIntStateOf(MonitoringPreferences.sessionMinutes(context)) }
    var sessionActive by remember { mutableStateOf(MonitoringPreferences.isActive(context)) }
    var sessionCounting by remember { mutableStateOf(MonitoringPreferences.isCounting(context)) }
    var refreshingUsage by remember { mutableStateOf(false) }
    var showUsageOnboarding by remember {
        mutableStateOf(
            !NetworkUsageRepository.hasUsageAccess(context) &&
                !OnboardingPreferences.hasSeenUsageAccess(context)
        )
    }
    var showWelcomeOnboarding by remember {
        mutableStateOf(
            !NetworkUsageRepository.hasUsageAccess(context) &&
                !OnboardingPreferences.hasSeenWelcome(context) &&
                !OnboardingPreferences.hasSeenUsageAccess(context)
        )
    }
    var showInitialConfiguration by remember {
        mutableStateOf(
            !showWelcomeOnboarding && !showUsageOnboarding &&
                !OnboardingPreferences.hasSeenInitialConfiguration(context)
        )
    }
    var showBreakIntervention by remember { mutableStateOf(false) }
    var activeIntervention by remember { mutableStateOf<InterventionPresentation?>(null) }
    var guidedDemoState by remember { mutableStateOf(GuidedDemoSession.load(context)) }
    var guidedDemoElapsedMillis by remember { mutableLongStateOf(guidedDemoState.elapsedMillis()) }
    var selectedNav by remember { mutableIntStateOf(0) }
    val mainActivity = context as? MainActivity
    val launchIntent = mainActivity?.launchIntent

    LaunchedEffect(guidedDemoState.runId, guidedDemoState.active) {
        if (guidedDemoState.active) {
            while (true) {
                val current = GuidedDemoSession.load(context)
                if (!current.active) {
                    guidedDemoState = current
                    break
                }
                val elapsed = current.elapsedMillis()
                guidedDemoElapsedMillis = elapsed
                GuidedDemoTimeline.dueStages(elapsed, current.attemptedStagesMask).forEach { stage ->
                    val error = GuidedDemoNotifications.post(context, current.runId, stage)
                    guidedDemoState = GuidedDemoSession.markAttempt(context, stage, error)
                    if (error != null) {
                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                    }
                }
                if (!guidedDemoState.active) {
                    guidedDemoElapsedMillis = GuidedDemoTimeline.TOTAL_DURATION_MILLIS
                    break
                }
                kotlinx.coroutines.delay(250L)
            }
        }
    }

    LaunchedEffect(launchIntent) {
        val incoming = launchIntent ?: return@LaunchedEffect
        val isGuidedDemo = incoming.getBooleanExtra(InterventionIntent.EXTRA_GUIDED_DEMO, false)
        val demoRunId = incoming.getLongExtra(InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID, 0L)
        val validDemoRun = isGuidedDemo && GuidedDemoSession.matchesRun(context, demoRunId)
        val stage = InterventionStage.fromId(
            incoming.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE)
        )
        val legacyBreakIntent = incoming.getBooleanExtra(
            SessionAlertNotifier.EXTRA_SHOW_BREAK_INTERVENTION,
            false
        )
        val routedStage = stage ?: if (legacyBreakIntent) InterventionStage.FULL_BREAK else null
        if (isGuidedDemo && !validDemoRun) {
            Toast.makeText(context, "This Guided Demo has been stopped or reset.", Toast.LENGTH_LONG).show()
        } else if (routedStage == InterventionStage.GENTLE_REMINDER) {
            selectedNav = 0
            if (validDemoRun) {
                activeIntervention = null
                Toast.makeText(
                    context,
                    "Guided Demo · Gentle Reminder · simulated 15-minute session",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else if (routedStage != null) {
            activeIntervention = if (validDemoRun) {
                InterventionPresentation(
                    stage = routedStage,
                    appName = "TikTok (DEMO)",
                    sessionDurationMillis = routedStage.minutes * 60_000L,
                    networkBytes = null,
                    guidedDemo = true
                )
            } else {
                InterventionPresentation(
                    stage = routedStage,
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
    var selectedBudgetNetwork by remember { mutableStateOf(BudgetNetworkType.CELLULAR) }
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
            return
        }
        refreshingUsage = true
        executor.execute {
            val result = runCatching { NetworkUsageRepository.queryToday(context) }
            Handler(Looper.getMainLooper()).post {
                val snapshot = result.getOrNull()
                usageSnapshot = snapshot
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
                budgetUpdatedAtMillis = BudgetPreferences.lastUpdatedAtMillis(context)
                monitoredAppKeys = MonitoredAppsPreferences.enabledKeys(context)
                reconcileMonitoringState(refreshStatus = true)
                sessionMinutes = MonitoringPreferences.sessionMinutes(context)
                sessionActive = MonitoringPreferences.isActive(context)
                sessionCounting = MonitoringPreferences.isCounting(context)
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
                sessionCounting = MonitoringPreferences.isCounting(context)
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

    if (showWelcomeOnboarding) {
        app.unscroll.ui.onboarding.WelcomeOnboardingScreen(
            modifier = Modifier.fillMaxSize().padding(WindowInsets.systemBars.asPaddingValues()),
            onGetStarted = {
                OnboardingPreferences.markWelcomeSeen(context)
                showWelcomeOnboarding = false
            }
        )
        return
    }

    if (showUsageOnboarding) {
        UsageAccessOnboardingScreen(
            modifier = Modifier.fillMaxSize().padding(WindowInsets.systemBars.asPaddingValues()),
            onBack = {
                showWelcomeOnboarding = true
            },
            onSkip = {
                OnboardingPreferences.markUsageAccessSeen(context)
                showUsageOnboarding = false
                showInitialConfiguration = !OnboardingPreferences.hasSeenInitialConfiguration(context)
            },
            onContinue = {
                OnboardingPreferences.markUsageAccessSeen(context)
                showUsageOnboarding = false
                showInitialConfiguration = !OnboardingPreferences.hasSeenInitialConfiguration(context)
            }
        )
        return
    }

    if (showInitialConfiguration) {
        app.unscroll.ui.onboarding.InitialConfigurationScreen(
            modifier = Modifier.fillMaxSize().padding(WindowInsets.systemBars.asPaddingValues()),
            config = budgetConfig,
            selectedAppKeys = monitoredAppKeys,
            onBack = {
                showInitialConfiguration = false
                showUsageOnboarding = true
            },
            onSkip = {
                OnboardingPreferences.markInitialConfigurationSeen(context)
                showInitialConfiguration = false
            },
            onSave = { updatedConfig, selectedKeys ->
                val supportedKeys = selectedKeys.intersect(MonitoredAppsPreferences.allKeys.toSet())
                BudgetPreferences.save(context, updatedConfig)
                MonitoredAppsPreferences.allKeys.forEach { key ->
                    MonitoredAppsPreferences.setEnabled(context, key, key in supportedKeys)
                }
                budgetConfig = updatedConfig
                budgetUpdatedAtMillis = BudgetPreferences.lastUpdatedAtMillis(context)
                monitoredAppKeys = supportedKeys
                OnboardingPreferences.markInitialConfigurationSeen(context)
                showInitialConfiguration = false
                if (!monitoring) {
                    if (hasInstalledSelectedApp(context, supportedKeys)) {
                        toggleMonitoring()
                    } else {
                        Toast.makeText(
                            context,
                            "Select an installed app to start monitoring.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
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
                    0 -> HomeHeader()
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
                            val scheduled = if (intervention.guidedDemo) {
                                GuidedDemoNotifications.scheduleSnooze(
                                    context,
                                    guidedDemoState.runId,
                                    intervention.stage
                                )
                            } else {
                                SessionAlertNotifier.scheduleSnooze(
                                    context,
                                    intervention.stage
                                )
                            }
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
                            val scheduled = if (intervention.guidedDemo) {
                                GuidedDemoNotifications.scheduleSnooze(
                                    context,
                                    guidedDemoState.runId,
                                    intervention.stage
                                )
                            } else {
                                SessionAlertNotifier.scheduleSnooze(
                                    context,
                                    intervention.stage
                                )
                            }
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
                            budgetUpdatedAtMillis = BudgetPreferences.lastUpdatedAtMillis(context)
                            showEditBudgets = false
                        },
                        onCancel = { showEditBudgets = false }
                    )
                } else {
                    BudgetsScreen(
                        modifier = Modifier.weight(1f),
                        config = budgetConfig,
                        monitoredAppKeys = monitoredAppKeys,
                        usage = usageSnapshot,
                        refreshingUsage = refreshingUsage,
                        monitoringEnabled = monitoring,
                        budgetUpdatedAtMillis = budgetUpdatedAtMillis,
                        selectedNetwork = selectedBudgetNetwork,
                        onNetworkSelected = { selectedBudgetNetwork = it },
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
                    guidedDemoState = guidedDemoState,
                    guidedDemoElapsedMillis = guidedDemoElapsedMillis,
                    onStartGuidedDemo = {
                        if (!guidedDemoState.active) {
                            GuidedDemoNotifications.cancelAll(context)
                            guidedDemoState = GuidedDemoSession.start(context)
                            guidedDemoElapsedMillis = 0L
                        }
                    },
                    onStopGuidedDemo = {
                        guidedDemoState = GuidedDemoSession.stop(context)
                        guidedDemoElapsedMillis = 0L
                        if (activeIntervention?.guidedDemo == true) activeIntervention = null
                    }
                )
                else -> HomeDashboardContent(
                    modifier = Modifier.weight(1f),
                    monitoring = monitoring,
                    sessionActive = sessionActive,
                    sessionCounting = sessionCounting,
                    sessionMinutes = sessionMinutes,
                    monitoringStatus = monitoringStatus,
                    onToggleMonitoring = ::toggleMonitoring,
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

private fun hasInstalledSelectedApp(context: Context, selectedKeys: Set<String>): Boolean =
    selectedKeys.any { key ->
        MonitoredAppsPreferences.packageNamesFor(key).any { packageName ->
            runCatching {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(packageName, 0)
            }.isSuccess
        }
    }

@Suppress("DEPRECATION")
private fun isMonitoringServiceForeground(context: Context): Boolean {
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    return activityManager.getRunningServices(Int.MAX_VALUE).any { service ->
        service.service.className == UsageMonitoringService::class.java.name && service.foreground
    }
}

@Composable
private fun TopBar() {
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
            WifiNetworkLabel()

        }
    }
}
