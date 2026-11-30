package app.unscroll

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.unscroll.ui.alerts.InterventionIntent
import app.unscroll.alerts.GuidedDemoSession
import app.unscroll.ui.dashboard.Dashboard
import app.unscroll.ui.theme.UnscrollTheme

class MainActivity : ComponentActivity() {
    var launchIntent by mutableStateOf<android.content.Intent?>(null)
        private set

    fun consumeLaunchIntent(intent: android.content.Intent) {
        if (launchIntent === intent) {
            launchIntent = null
            val clearedIntent = android.content.Intent(intent).apply {
                removeExtra(InterventionIntent.EXTRA_INTERVENTION_STAGE)
                removeExtra(InterventionIntent.EXTRA_TEST_PREVIEW)
                removeExtra(InterventionIntent.EXTRA_SHOW_BREAK_INTERVENTION)
                removeExtra(InterventionIntent.EXTRA_GUIDED_DEMO)
                removeExtra(InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID)
            }
            setIntent(clearedIntent)
        }
    }

    override fun onDestroy() {
        if (isFinishing) GuidedDemoSession.interrupt(this)
        super.onDestroy()
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchIntent = intent
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launchIntent = intent
        enableEdgeToEdge()
        setContent {
            UnscrollTheme(darkTheme = false, dynamicColor = false) {
                Dashboard()
            }
        }
    }
}
