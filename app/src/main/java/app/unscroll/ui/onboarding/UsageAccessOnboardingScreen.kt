package app.unscroll.ui.onboarding

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import android.content.pm.PackageManager
import android.Manifest
import app.unscroll.ui.settings.areAppNotificationsEnabled
import app.unscroll.ui.settings.hasNotificationPermission
import app.unscroll.ui.settings.isBackgroundUsageAllowed
import app.unscroll.ui.settings.isBatteryUnrestricted
import app.unscroll.ui.settings.openBackgroundUsageSettings
import app.unscroll.ui.settings.openBatteryOptimizationSettings
import app.unscroll.ui.settings.openNotificationSettings
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.settings.SettingsIconTile
import app.unscroll.ui.theme.AppBarTitleStyle
import app.unscroll.ui.theme.BodyTextStyle
import app.unscroll.ui.theme.CardSurface
import app.unscroll.ui.theme.Canvas as AppCanvas
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.PrimaryActionBlue
import app.unscroll.ui.theme.PrimaryActionBlueTint
import app.unscroll.ui.theme.PositiveStatus
import app.unscroll.ui.theme.PositiveStatusTint
import app.unscroll.ui.theme.SubtleBorder
import app.unscroll.ui.theme.UnscrollDimensions
import app.unscroll.ui.theme.WarningStatus
import app.unscroll.ui.theme.WarningStatusTint
import app.unscroll.ui.theme.SmallLabelStyle
import app.unscroll.ui.theme.SupportingTextStyle

private val PermissionBackground = AppCanvas
private val PermissionBlue = PrimaryActionBlue
private val PermissionBlueTint = PrimaryActionBlueTint
private val PermissionMint = PositiveStatusTint
private val PermissionMintDark = PositiveStatus
private val PermissionAmber = WarningStatusTint
private val PermissionAmberDark = WarningStatus
private val PermissionBorder = SubtleBorder

@Composable
internal fun UsageAccessOnboardingScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    var usageGranted by remember { mutableStateOf(context.hasUsageAccessForOnboarding()) }
    var notificationsGranted by remember { mutableStateOf(context.hasNotificationPermission() && context.areAppNotificationsEnabled()) }
    var backgroundUsageAllowed by remember { mutableStateOf(context.isBackgroundUsageAllowed()) }
    var batteryUnrestricted by remember { mutableStateOf(context.isBatteryUnrestricted()) }
    var notificationRequestDenied by remember { mutableStateOf(false) }

    fun refreshPermissions() {
        usageGranted = context.hasUsageAccessForOnboarding()
        notificationsGranted = context.hasNotificationPermission() && context.areAppNotificationsEnabled()
        backgroundUsageAllowed = context.isBackgroundUsageAllowed()
        batteryUnrestricted = context.isBatteryUnrestricted()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationRequestDenied = !granted
        refreshPermissions()
    }
    val lifecycleOwner = context as? LifecycleOwner

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshPermissions()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    Column(
        modifier.fillMaxSize().background(PermissionBackground),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingStepHeader(title = "Permissions", step = 1, onBack = onBack)
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin)
                .padding(top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Grant Required Permissions",
                    color = Ink,
                    style = app.unscroll.ui.theme.PageHeadingStyle
                )
                Text(
                    "Set up app activity access and notifications. Background and battery settings can affect how reliably monitoring continues.",
                    color = Muted,
                    style = BodyTextStyle.copy(lineHeight = 21.sp)
                )
            }

            PermissionCard(
                title = "Usage Access",
                status = if (usageGranted) "Granted" else "Needs Permission",
                isGranted = usageGranted,
                icon = PermissionIcon.Usage,
                description = "Shows which supported app is open and reads Android's available per-app network totals.",
                actionLabel = if (usageGranted) "Manage Android Settings" else "Open Android Settings",
                onAction = { context.openUsageAccessSettingsForOnboarding() }
            )

            PermissionCard(
                title = "Notification Alerts",
                status = if (notificationsGranted) "Granted" else "Needs Permission",
                isGranted = notificationsGranted,
                icon = PermissionIcon.Notifications,
                description = "Delivers session reminders and intervention alerts.",
                actionLabel = if (notificationsGranted) null else "Enable Notifications",
                onAction = {
                    if (Build.VERSION.SDK_INT >= 33 &&
                        !notificationRequestDenied &&
                        !context.hasNotificationPermission()
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.openNotificationSettings()
                    }
                }
            )

            PermissionCard(
                title = "Background Usage",
                status = if (backgroundUsageAllowed) "Allowed" else "Restricted",
                isGranted = backgroundUsageAllowed,
                icon = PermissionIcon.Background,
                description = if (backgroundUsageAllowed) {
                    "Allows monitoring to continue when Unscroll is not open. Android may still apply background limits."
                } else {
                    "Android may pause monitoring while Unscroll is in the background."
                },
                actionLabel = "Manage Settings",
                onAction = { context.openBackgroundUsageSettings() }
            )

            PermissionCard(
                title = "Battery Optimization",
                status = if (batteryUnrestricted) "Unrestricted" else "Optimized",
                isGranted = batteryUnrestricted,
                icon = PermissionIcon.Battery,
                description = if (batteryUnrestricted) {
                    "Battery optimization is off. Unscroll may use more battery while working in the background."
                } else {
                    "Android may limit background activity to save battery. This is the normal setting."
                },
                actionLabel = "Manage Settings",
                onAction = { context.openBatteryOptimizationSettings() },
                attentionNeeded = false
            )

            Row(
                Modifier.fillMaxWidth().clip(UnscrollDimensions.StandardCardShape)
                    .background(PermissionBlueTint).padding(UnscrollDimensions.CardContentPadding),
                verticalAlignment = Alignment.Top
            ) {
                SettingsIconTile("privacy", PermissionBlueTint, PermissionBlue, UnscrollDimensions.IconContainerSize)
                Spacer(Modifier.width(11.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Preferences stay on this device", color = Ink, style = SmallLabelStyle.copy(fontWeight = FontWeight.Bold))
                    Text(
                        "Session and budget preferences are stored on this phone. Unscroll does not read screen or message content.",
                        color = Muted, style = SupportingTextStyle.copy(fontSize = 13.sp, lineHeight = 19.sp)
                    )
                }
            }

        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = UnscrollDimensions.ScreenHorizontalMargin).padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { if (usageGranted) onContinue() else onSkip() },
                modifier = Modifier.fillMaxWidth().height(UnscrollDimensions.PrimaryButtonHeight),
                shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
                colors = ButtonDefaults.buttonColors(containerColor = PermissionBlue, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
            ) {
                Text("Continue to App Setup   →", style = AppBarTitleStyle)
            }
            Text(
                "You can adjust these permissions anytime in Android System Settings.",
                Modifier.padding(horizontal = 12.dp).padding(top = 11.dp),
                color = Muted, style = SupportingTextStyle.copy(fontSize = 12.sp, lineHeight = 17.sp), textAlign = TextAlign.Center
            )
        }
    }
}

private enum class PermissionIcon(val glyph: String) {
    Usage("usage"),
    Notifications("notification"),
    Background("background"),
    Battery("battery"),
    Privacy("privacy")
}

@Composable
private fun PermissionCard(
    title: String,
    status: String,
    isGranted: Boolean,
    icon: PermissionIcon,
    description: String,
    actionLabel: String?,
    onAction: () -> Unit,
    attentionNeeded: Boolean = !isGranted
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = UnscrollDimensions.StandardCardShape,
        color = CardSurface,
        shadowElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, PermissionBorder)
    ) {
        Column(
            Modifier.padding(UnscrollDimensions.CardContentPadding),
            verticalArrangement = Arrangement.spacedBy(UnscrollDimensions.HeaderContentSpacing)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SettingsIconTile(
                    name = icon.glyph,
                    background = if (icon == PermissionIcon.Notifications) PermissionMint else PermissionBlueTint,
                    foreground = if (icon == PermissionIcon.Notifications) PermissionMintDark else PermissionBlue,
                    size = 44.dp
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    title,
                    modifier = Modifier.weight(1f),
                    color = Ink,
                    style = app.unscroll.ui.theme.CardTitleStyle
                )
                StatusBadge(status, isGranted, attentionNeeded)
            }
            Text(description, color = Muted, style = BodyTextStyle.copy(lineHeight = 22.sp))
            if (actionLabel != null) {
                TextButtonSurface(label = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
private fun StatusBadge(text: String, isGranted: Boolean, attentionNeeded: Boolean) {
    val bg = when {
        attentionNeeded -> PermissionAmber
        isGranted -> PermissionMint
        else -> PermissionBlueTint
    }
    val fg = when {
        attentionNeeded -> PermissionAmberDark
        isGranted -> PermissionMintDark
        else -> PermissionBlue
    }
    Row(
        Modifier.clip(CircleShape).background(bg).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(6.dp))
        Text(text, color = fg, style = SmallLabelStyle.copy(fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun TextButtonSurface(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(UnscrollDimensions.ControlCornerRadius),
        color = PermissionBlueTint
    ) {
        Row(
            Modifier.padding(horizontal = UnscrollDimensions.CardContentPadding, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SettingsGlyph("settings", PermissionBlue, Modifier.size(UnscrollDimensions.StandardIconSize))
                Spacer(Modifier.width(9.dp))
                Text(label, color = Ink, style = SupportingTextStyle.copy(fontWeight = FontWeight.SemiBold))
            }
            SettingsGlyph("external", Muted, Modifier.size(18.dp))
        }
    }
}

@Composable
private fun IconTile(icon: PermissionIcon, background: Color, foreground: Color, tileSize: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier.size(tileSize).clip(CircleShape).background(background),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(tileSize * .52f)) {
            val c = center
            val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
            when (icon) {
                PermissionIcon.Usage -> {
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .82f), androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .2f), strokeWidth = 2.dp.toPx())
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .12f, size.height * .82f), androidx.compose.ui.geometry.Offset(size.width * .86f, size.height * .82f), strokeWidth = 2.dp.toPx())
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .67f), androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .48f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .48f), androidx.compose.ui.geometry.Offset(size.width * .58f, size.height * .58f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .58f, size.height * .58f), androidx.compose.ui.geometry.Offset(size.width * .82f, size.height * .25f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawCircle(foreground, radius = size.minDimension * .12f, center = androidx.compose.ui.geometry.Offset(size.width * .77f, size.height * .25f), style = stroke)
                }
                PermissionIcon.Notifications -> {
                    val bell = Path().apply {
                        moveTo(c.x, size.height * .1f)
                        cubicTo(size.width * .3f, size.height * .1f, size.width * .18f, size.height * .28f, size.width * .18f, size.height * .45f)
                        lineTo(size.width * .14f, size.height * .73f)
                        lineTo(size.width * .86f, size.height * .73f)
                        lineTo(size.width * .82f, size.height * .45f)
                        cubicTo(size.width * .82f, size.height * .28f, size.width * .7f, size.height * .1f, c.x, size.height * .1f)
                    }
                    drawPath(bell, foreground, style = stroke)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .38f, size.height * .84f), androidx.compose.ui.geometry.Offset(size.width * .62f, size.height * .84f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                PermissionIcon.Background -> {
                    drawArc(
                        color = foreground,
                        startAngle = 40f,
                        sweepAngle = 280f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * .18f, size.height * .18f),
                        size = androidx.compose.ui.geometry.Size(size.width * .64f, size.height * .64f),
                        style = stroke
                    )
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .5f), androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .28f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .5f, size.height * .5f), androidx.compose.ui.geometry.Offset(size.width * .68f, size.height * .58f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                PermissionIcon.Battery -> {
                    drawRoundRect(
                        foreground,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * .22f, size.height * .2f),
                        size = androidx.compose.ui.geometry.Size(size.width * .56f, size.height * .66f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                        style = stroke
                    )
                    drawRect(
                        foreground,
                        topLeft = androidx.compose.ui.geometry.Offset(size.width * .4f, size.height * .08f),
                        size = androidx.compose.ui.geometry.Size(size.width * .2f, size.height * .12f)
                    )
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .55f, size.height * .3f), androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .53f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .53f), androidx.compose.ui.geometry.Offset(size.width * .55f, size.height * .53f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(foreground, androidx.compose.ui.geometry.Offset(size.width * .55f, size.height * .53f), androidx.compose.ui.geometry.Offset(size.width * .44f, size.height * .73f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
                PermissionIcon.Privacy -> {
                    val shield = Path().apply {
                        moveTo(c.x, size.height * .1f)
                        lineTo(size.width * .82f, size.height * .28f)
                        lineTo(size.width * .75f, size.height * .66f)
                        lineTo(c.x, size.height * .9f)
                        lineTo(size.width * .25f, size.height * .66f)
                        lineTo(size.width * .18f, size.height * .28f)
                        close()
                    }
                    drawPath(shield, foreground)
                    drawLine(Color.White, androidx.compose.ui.geometry.Offset(size.width * .35f, size.height * .5f), androidx.compose.ui.geometry.Offset(size.width * .47f, size.height * .62f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                    drawLine(Color.White, androidx.compose.ui.geometry.Offset(size.width * .47f, size.height * .62f), androidx.compose.ui.geometry.Offset(size.width * .68f, size.height * .38f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        }
    }
}

@Composable
private fun StepSettingsGlyph() {
    Canvas(Modifier.size(15.dp)) {
        val strokeWidth = 1.5.dp.toPx()
        val rows = listOf(size.height * .22f, size.height * .5f, size.height * .78f)
        rows.forEachIndexed { index, y ->
            drawLine(
                PermissionBlue,
                androidx.compose.ui.geometry.Offset(size.width * .12f, y),
                androidx.compose.ui.geometry.Offset(size.width * .88f, y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            val x = if (index == 1) size.width * .68f else size.width * .38f
            drawCircle(PermissionBlue, radius = 2.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
        }
    }
}

@Composable
private fun AndroidSettingsGlyph() {
    Canvas(Modifier.size(18.dp)) {
        val strokeWidth = 1.7.dp.toPx()
        drawRoundRect(
            PermissionBlue,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * .24f, size.height * .08f),
            size = androidx.compose.ui.geometry.Size(size.width * .52f, size.height * .84f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
            style = Stroke(strokeWidth)
        )
        drawRect(
            PermissionBlue,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * .42f, size.height * .42f),
            size = androidx.compose.ui.geometry.Size(size.width * .16f, size.height * .16f),
            style = Stroke(strokeWidth)
        )
    }
}

@Composable
private fun ExternalLinkGlyph() {
    Canvas(Modifier.size(17.dp)) {
        val strokeWidth = 1.8.dp.toPx()
        drawLine(
            Color(0xFF667085),
            androidx.compose.ui.geometry.Offset(size.width * .52f, size.height * .18f),
            androidx.compose.ui.geometry.Offset(size.width * .84f, size.height * .18f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            Color(0xFF667085),
            androidx.compose.ui.geometry.Offset(size.width * .84f, size.height * .18f),
            androidx.compose.ui.geometry.Offset(size.width * .84f, size.height * .5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawLine(
            Color(0xFF667085),
            androidx.compose.ui.geometry.Offset(size.width * .82f, size.height * .2f),
            androidx.compose.ui.geometry.Offset(size.width * .46f, size.height * .56f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        val square = Path().apply {
            moveTo(size.width * .68f, size.height * .5f)
            lineTo(size.width * .68f, size.height * .82f)
            lineTo(size.width * .16f, size.height * .82f)
            lineTo(size.width * .16f, size.height * .3f)
            lineTo(size.width * .48f, size.height * .3f)
        }
        drawPath(square, Color(0xFF667085), style = Stroke(strokeWidth))
    }
}

private fun Context.hasUsageAccessForOnboarding(): Boolean = runCatching {
    val appOps = getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
    appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        packageName
    ) == AppOpsManager.MODE_ALLOWED
}.getOrDefault(false)

private fun Context.openUsageAccessSettingsForOnboarding() {
    val packageIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        .setData(Uri.parse("package:$packageName"))
    if (tryOpenSettings(packageIntent)) return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val appIntent = Intent(Settings.ACTION_APP_USAGE_SETTINGS)
            .putExtra(Intent.EXTRA_PACKAGE_NAME, packageName)
        if (tryOpenSettings(appIntent)) return
    }
    tryOpenSettings(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
}

private fun Context.tryOpenSettings(intent: Intent): Boolean =
    runCatching {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)
