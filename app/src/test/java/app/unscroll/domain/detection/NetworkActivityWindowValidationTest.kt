package app.unscroll.domain.detection

import org.junit.Assert.assertEquals
import org.junit.Test

internal class NetworkActivityWindowValidationTest {
    private val config = DetectionConfig(samplingIntervalSeconds = 60, idleGapMinutes = 3)
    private val pkg = "com.zhiliaoapp.musically"

    @Test
    fun mismatchedMobileAndWifiWindowsAreNotSummedOrCounted() {
        var wall = 1_800_000_000_000L
        var elapsed = 100_000L
        var mobile = 1_000_000L
        var wifi = 2_000_000L
        var state = NetworkActivityLogic.evaluate(
            NetworkSessionState(), pkg, wall - 1_000L, snapshot(wall, elapsed, mobile, wifi),
            wall, elapsed, config, emptySet()
        ).state

        wall += 60_000L
        elapsed += 60_000L
        mobile += 220 * 1024L
        val mobileOnly = NetworkActivityLogic.evaluate(
            state, pkg, wall - 60_001L, snapshot(wall, elapsed, mobile, null),
            wall, elapsed, config, emptySet()
        )
        assertEquals(NetworkActivityClassification.ACTIVE, mobileOnly.classification)
        state = mobileOnly.state

        wall += 30_000L
        elapsed += 30_000L
        mobile += 110 * 1024L
        wifi += 220 * 1024L
        val reconnected = NetworkActivityLogic.evaluate(
            state, pkg, wall - 120_001L, snapshot(wall, elapsed, mobile, wifi),
            wall, elapsed, config, emptySet()
        )
        assertEquals(NetworkActivityClassification.UNKNOWN, reconnected.classification)
        assertEquals(0, reconnected.sessionMinutes)
    }

    @Test
    fun duplicateSnapshotDoesNotMoveAnyCounterBaseline() {
        val wall = 1_800_000_000_000L
        val elapsed = 100_000L
        val app = NetworkActivityCounters(
            "tiktok", "uid-1", setOf(pkg), 1_000_000L, 2_000_000L
        )
        val first = NetworkActivitySnapshot(wall, elapsed, 1L, listOf(app))
        val baseline = NetworkActivityLogic.evaluate(
            NetworkSessionState(), pkg, wall - 1L, first, wall, elapsed, config, emptySet()
        ).state
        val duplicate = first.copy(apps = listOf(app.copy(mobileBytes = 9_000_000L)))
        val update = NetworkActivityLogic.evaluate(
            baseline, pkg, wall - 1L, duplicate, wall, elapsed, config, emptySet()
        )
        assertEquals(NetworkActivityClassification.UNKNOWN, update.classification)
        assertEquals(baseline.baselines, update.state.baselines)
    }

    private fun snapshot(
        wall: Long,
        elapsed: Long,
        mobile: Long,
        wifi: Long?
    ) = NetworkActivitySnapshot(
        wallTimeMillis = wall,
        elapsedRealtimeMillis = elapsed,
        localDayStartMillis = 1L,
        apps = listOf(
            NetworkActivityCounters(
                key = "tiktok",
                identity = "uid-1",
                packageNames = setOf(pkg),
                mobileBytes = mobile,
                wifiBytes = wifi
            )
        )
    )
}
