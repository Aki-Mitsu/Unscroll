package app.unscroll.ui.onboarding

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import app.unscroll.ui.theme.Card
import app.unscroll.ui.theme.Ink
import app.unscroll.ui.theme.Muted
import app.unscroll.ui.theme.OnPrimary
import app.unscroll.ui.theme.Outline
import app.unscroll.ui.theme.Soft
import app.unscroll.ui.theme.Teal

@Composable
internal fun UsageAccessOnboardingScreen(
    modifier: Modifier = Modifier,
    onSkip: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasUsageAccessForOnboarding()) }
    val lifecycleOwner = context as? LifecycleOwner

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                granted = context.hasUsageAccessForOnboarding()
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    Column(
        modifier.fillMaxSize().background(Soft)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⌛  Unscroll", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(if (granted) "Step 2 of 2" else "Step 1 of 2", color = Muted, fontSize = 13.sp)
        }

        Column(
            Modifier.fillMaxWidth().weight(1f).padding(vertical = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                if (granted) "Usage Access is ready" else "Allow Usage Access to spot doomscrolling",
                color = Ink,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                if (granted) {
                    "Unscroll can now check when a supported social app is in the foreground. You can change this permission any time in Android Settings."
                } else {
                    "Usage Access lets Unscroll check foreground app activity and request available per-app network byte totals for TikTok, Instagram, and Facebook."
                },
                Modifier.padding(top = 12.dp),
                color = Muted,
                fontSize = 16.sp,
                lineHeight = 24.sp
            )

            Column(
                Modifier.fillMaxWidth().padding(top = 24.dp).clip(RoundedCornerShape(16.dp))
                    .background(Card).border(1.dp, Outline, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                PrivacyPoint(
                    title = "Only activity and byte totals",
                    detail = "Unscroll does not inspect messages, videos, or screen content."
                )
                PrivacyPoint(
                    title = "Private and on-device",
                    detail = "Session and budget preferences are stored on this phone."
                )
            }
        }

        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (granted) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
                ) {
                    Text("Continue to Unscroll", modifier = Modifier.padding(vertical = 5.dp), fontSize = 15.sp)
                }
            } else {
                Button(
                    onClick = { context.openUsageAccessSettingsForOnboarding() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal, contentColor = OnPrimary)
                ) {
                    Text("Open Usage Access settings", modifier = Modifier.padding(vertical = 5.dp), fontSize = 15.sp)
                }
                TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
                    Text("Skip for now", color = Muted, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PrivacyPoint(title: String, detail: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Surface(color = Soft, shape = RoundedCornerShape(10.dp)) {
            Text("✓", Modifier.padding(horizontal = 10.dp, vertical = 7.dp), color = Teal, fontSize = 16.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
        }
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
