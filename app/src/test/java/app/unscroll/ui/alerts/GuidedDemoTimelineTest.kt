package app.unscroll.ui.alerts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuidedDemoTimelineTest {
    @Test
    fun stagesBecomeDueAtFifteenThirtyAndFortyFiveSeconds() {
        assertEquals(listOf(InterventionStage.GENTLE_REMINDER),
            GuidedDemoTimeline.dueStages(15_000L, 0))
        assertEquals(listOf(InterventionStage.GENTLE_REMINDER, InterventionStage.FRICTION_ALARM),
            GuidedDemoTimeline.dueStages(30_000L, 0))
        assertEquals(InterventionStage.FULL_BREAK,
            GuidedDemoTimeline.dueStages(45_000L, 0).last())
    }

    @Test
    fun attemptedStagesAreNotRepeated() {
        val mask = (1 shl InterventionStage.GENTLE_REMINDER.ordinal) or
            (1 shl InterventionStage.FRICTION_ALARM.ordinal)
        assertEquals(listOf(InterventionStage.FULL_BREAK),
            GuidedDemoTimeline.dueStages(45_000L, mask))
        assertFalse(GuidedDemoTimeline.dueStages(45_000L, 7)
            .any { it == InterventionStage.FRICTION_ALARM })
    }

    @Test
    fun progressIsBounded() {
        assertEquals(0f, GuidedDemoTimeline.progress(0L))
        assertEquals(.5f, GuidedDemoTimeline.progress(22_500L))
        assertEquals(1f, GuidedDemoTimeline.progress(90_000L))
        assertTrue(GuidedDemoTimeline.progress(-1L) >= 0f)
    }
}
