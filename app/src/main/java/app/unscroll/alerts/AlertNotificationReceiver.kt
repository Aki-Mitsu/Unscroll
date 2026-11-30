package app.unscroll.alerts

import android.content.BroadcastReceiver
import android.app.NotificationManager
import android.content.Context
import android.content.Intent

class AlertNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_SHOW_GUIDED_DEMO_SNOOZE -> {
                val runId = intent.getLongExtra(
                    app.unscroll.ui.alerts.InterventionIntent.EXTRA_GUIDED_DEMO_RUN_ID, 0L
                )
                val stage = app.unscroll.ui.alerts.InterventionStage.fromId(
                    intent.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE)
                )
                if (stage != null && GuidedDemoSession.matchesRun(context, runId)) {
                    GuidedDemoNotifications.post(context, runId, stage)
                }
            }
            ACTION_SHOW_INTERVENTION -> SessionAlertNotifier.showSnoozed(
                context,
                intent.getStringExtra(SessionAlertNotifier.EXTRA_INTERVENTION_STAGE)
            )
            ACTION_DISMISS_INTERVENTION -> context
                .getSystemService(NotificationManager::class.java)
                .cancel(intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1))
        }
    }

    companion object {
        const val ACTION_SHOW_INTERVENTION = "app.unscroll.alerts.SHOW_INTERVENTION"
        const val ACTION_SHOW_GUIDED_DEMO_SNOOZE = "app.unscroll.alerts.SHOW_GUIDED_DEMO_SNOOZE"
        const val ACTION_DISMISS_INTERVENTION = "app.unscroll.alerts.DISMISS_INTERVENTION"
        const val EXTRA_NOTIFICATION_ID = "app.unscroll.alerts.NOTIFICATION_ID"
    }
}
