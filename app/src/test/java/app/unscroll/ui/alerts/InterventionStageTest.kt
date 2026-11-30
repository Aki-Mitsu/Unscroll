package app.unscroll.ui.alerts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertFalse
import org.junit.Test

internal class InterventionStageTest {
    @Test
    fun stageRoutesUseTheThreeConfiguredInterventionStages() {
        assertEquals(InterventionStage.GENTLE_REMINDER, InterventionStage.fromId("gentle_reminder"))
        assertEquals(InterventionStage.FRICTION_ALARM, InterventionStage.fromId("friction_alarm"))
        assertEquals(InterventionStage.FULL_BREAK, InterventionStage.fromId("full_break"))
        assertNull(InterventionStage.fromId("unknown"))
    }

    @Test
    fun stagesKeepTheirConfiguredThresholds() {
        assertEquals(15, InterventionStage.GENTLE_REMINDER.minutes)
        assertEquals(25, InterventionStage.FRICTION_ALARM.minutes)
        assertEquals(35, InterventionStage.FULL_BREAK.minutes)
    }

    @Test
    fun productionPresentationDoesNotInventSessionData() {
        val presentation = InterventionPresentation(InterventionStage.FRICTION_ALARM)

        assertEquals(InterventionStage.FRICTION_ALARM, presentation.stage)
        assertNull(presentation.appName)
        assertNull(presentation.sessionDurationMillis)
        assertNull(presentation.networkBytes)
        assertFalse(presentation.guidedDemo)
    }
}
