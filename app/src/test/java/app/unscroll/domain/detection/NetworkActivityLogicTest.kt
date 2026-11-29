package app.unscroll.domain.detection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class NetworkActivityLogicTest {
    private val config = DetectionConfig(samplingIntervalSeconds = 60, idleGapMinutes = 3)
    private val allStages = setOf(
        NetworkActivityLogic.GENTLE_REMINDER,
        NetworkActivityLogic.FOCUS_ALARM,
        NetworkActivityLogic.BREAK_PROMPT
    )

    @Test
    fun twoFreshActiveWindowsConfirmAndCreditOnlyAfterSecondWindow() {
        val h = Harness()
        val first = h.tick(mobileDelta = 200 * 1024L)
        assertEquals(NetworkActivityClassification.ACTIVE, first.classification)
        assertEquals(0, first.sessionMinutes)
        assertFalse(first.active)

        val second = h.tick(mobileDelta = 200 * 1024L)
        assertEquals(2, second.sessionMinutes)
        assertTrue(second.active)
    }

    @Test
    fun mobileAndWifiDeltasAreCombinedForSessionDetection() {
        val h = Harness()
        h.tick(mobileDelta = 100 * 1024L, wifiDelta = 100 * 1024L)
        val confirmed = h.tick(mobileDelta = 100 * 1024L, wifiDelta = 100 * 1024L)
        assertEquals(NetworkActivityClassification.ACTIVE, confirmed.classification)
        assertEquals(2, confirmed.sessionMinutes)
    }

    @Test
    fun belowThresholdWithBothAlignedNetworksIsInactive() {
        val h = Harness()
        val update = h.tick(mobileDelta = 60 * 1024L, wifiDelta = 40 * 1024L)
        assertEquals(NetworkActivityClassification.INACTIVE, update.classification)
        assertEquals(0, update.sessionMinutes)
    }

    @Test
    fun missingNetworkWithLowKnownRateIsUnknownNotInactive() {
        val h = Harness()
        val update = h.tick(mobileDelta = 100 * 1024L, wifiAvailable = false)
        assertEquals(NetworkActivityClassification.UNKNOWN, update.classification)
        assertEquals(0, update.sessionMinutes)
    }

    @Test
    fun missingNetworkCanConfirmActivityOnlyWhenKnownNetworkAloneMeetsThreshold() {
        val h = Harness()
        val first = h.tick(mobileDelta = 210 * 1024L, wifiAvailable = false)
        val second = h.tick(mobileDelta = 210 * 1024L, wifiAvailable = false)
        assertEquals(NetworkActivityClassification.ACTIVE, first.classification)
        assertEquals(2, second.sessionMinutes)
    }

    @Test
    fun unchangedStatisticsRemainUnknown() {
        val h = Harness()
        val update = h.tick(mobileDelta = 0L, wifiDelta = 0L)
        assertEquals(NetworkActivityClassification.UNKNOWN, update.classification)
        assertEquals(0, update.sessionMinutes)
    }

    @Test
    fun unknownWindowDoesNotEarnTimeAndRequiresTwoNewActiveWindows() {
        val h = Harness()
        h.tick(mobileDelta = 200 * 1024L)
        h.tick(mobileDelta = 200 * 1024L)
        val beforeUnknown = h.state.confirmedActiveMillis
        val unknown = h.tick(mobileDelta = 10 * 1024L, wifiAvailable = false)
        assertEquals(NetworkActivityClassification.UNKNOWN, unknown.classification)
        assertEquals(beforeUnknown, unknown.state.confirmedActiveMillis)

        h.tick(mobileDelta = 200 * 1024L)
        assertEquals(beforeUnknown, h.state.confirmedActiveMillis)
        val reacquired = h.tick(mobileDelta = 200 * 1024L)
        assertEquals(beforeUnknown + 2 * 60_000L, reacquired.state.confirmedActiveMillis)
    }

    @Test
    fun foregroundAppSwitchDiscardsAmbiguousWindow() {
        val h = Harness()
        h.switchToInstagramDuringNextWindow()
        val switched = h.tick(
            appKey = "instagram",
            packageName = "com.instagram.android",
            mobileDelta = 210 * 1024L
        )
        assertEquals(NetworkActivityClassification.UNKNOWN, switched.classification)
        val next = h.tick(
            appKey = "instagram",
            packageName = "com.instagram.android",
            mobileDelta = 210 * 1024L
        )
        assertEquals(NetworkActivityClassification.ACTIVE, next.classification)
        assertEquals(0, next.sessionMinutes)
    }

    @Test
    fun delayedAndLongWindowsAreDiscardedAndRebased() {
        val h = Harness()
        val delayed = h.tick(
            mobileDelta = 250 * 1024L,
            stepMillis = 120_000L
        )
        assertEquals(NetworkActivityClassification.UNKNOWN, delayed.classification)
        h.tick(mobileDelta = 210 * 1024L)
        val confirmed = h.tick(mobileDelta = 210 * 1024L)
        assertEquals(2, confirmed.sessionMinutes)
    }

    @Test
    fun counterDecreaseUidChangeAndDayChangeEstablishFreshBaselines() {
        val h = Harness()
        val reset = h.tick(mobileAbsolute = 20L)
        assertEquals(NetworkActivityClassification.UNKNOWN, reset.classification)
        val changedUid = h.tick(mobileDelta = 210 * 1024L, identity = "new-uid")
        assertEquals(NetworkActivityClassification.UNKNOWN, changedUid.classification)
        val changedDay = h.tick(
            mobileDelta = 210 * 1024L,
            localDayStart = h.dayStart + 86_400_000L
        )
        assertEquals(NetworkActivityClassification.UNKNOWN, changedDay.classification)
    }

    @Test
    fun expiredIdleGapClearsSessionAndInterventionMask() {
        val h = Harness()
        repeat(15) { h.tick(mobileDelta = 200 * 1024L) }
        assertTrue(h.state.firedStagesMask and 1 != 0)
        val now = h.wall + 181_000L
        val elapsed = h.elapsed + 181_000L
        val update = NetworkActivityLogic.evaluate(
            h.state, h.packageName, h.foregroundSince, null, now, elapsed, config, allStages
        )
        assertEquals(0, update.sessionMinutes)
        assertEquals(0, update.state.firedStagesMask)
    }

    @Test
    fun restartRebaselinesWithoutLosingConfirmedTimeOrFiredStages() {
        val h = Harness()
        repeat(15) { h.tick(mobileDelta = 200 * 1024L) }
        val oldDuration = h.state.confirmedActiveMillis
        val oldMask = h.state.firedStagesMask
        h.state = h.state.copy(
            baselines = emptyMap(),
            lastSnapshotWallMillis = 0L,
            lastSnapshotElapsedMillis = 0L,
            lastDayStartMillis = 0L,
            lastForegroundPackage = null,
            pendingWindow = null,
            activeRunConfirmed = false
        )
        val baseline = h.tick(mobileDelta = 200 * 1024L)
        assertEquals(oldDuration, baseline.state.confirmedActiveMillis)
        h.tick(mobileDelta = 200 * 1024L)
        val resumed = h.tick(mobileDelta = 200 * 1024L)
        assertTrue(resumed.state.confirmedActiveMillis > oldDuration)
        assertEquals(oldMask, resumed.state.firedStagesMask)
        assertTrue(resumed.triggeredStages.isEmpty())
    }

    @Test
    fun migrationNeverConvertsForegroundDurationAndPreservesMaskOnlyWhenEligible() {
        val h = Harness()
        val legacy = NetworkSessionState(
            migrationPending = true,
            firedStagesMask = 3,
            legacyLastActiveWallMillis = h.wall - 30_000L
        )
        val migrated = NetworkActivityLogic.evaluate(
            legacy, h.packageName, h.foregroundSince, h.snapshot(), h.wall, h.elapsed,
            config, allStages
        )
        assertEquals(0, migrated.state.confirmedActiveMillis)
        assertEquals(3, migrated.state.firedStagesMask)

        val ineligible = NetworkActivityLogic.evaluate(
            legacy, null, 0L, h.snapshot(), h.wall, h.elapsed, config, allStages
        )
        assertEquals(0, ineligible.state.firedStagesMask)
        assertEquals(0, ineligible.state.confirmedActiveMillis)
    }

    @Test
    fun stagesFireOnceAtConfirmedActiveDuration() {
        val h = Harness()
        val updates = (1..36).map { h.tick(mobileDelta = 200 * 1024L) }
        assertEquals(listOf(NetworkActivityLogic.GENTLE_REMINDER), updates[14].triggeredStages)
        assertEquals(listOf(NetworkActivityLogic.FOCUS_ALARM), updates[24].triggeredStages)
        assertEquals(listOf(NetworkActivityLogic.BREAK_PROMPT), updates[34].triggeredStages)
        assertTrue(updates.last().triggeredStages.isEmpty())
    }

    private inner class Harness {
        var wall = 1_800_000_000_000L
        var elapsed = 100_000L
        var dayStart = 1_799_971_200_000L
        var mobile = 1_000_000L
        var wifi = 2_000_000L
        var identity = "tiktok-uid-1"
        var appKey = "tiktok"
        var packageName = "com.zhiliaoapp.musically"
        var foregroundSince = wall - 60_000L
        var state = NetworkSessionState()

        init {
            state = NetworkActivityLogic.evaluate(
                previous = state,
                foregroundPackage = packageName,
                foregroundSinceWallMillis = foregroundSince,
                snapshot = snapshot(),
                wallNowMillis = wall,
                elapsedNowMillis = elapsed,
                config = config,
                enabledStages = allStages
            ).state
        }

        fun switchToInstagramDuringNextWindow() {
            wall += 60_000L
            elapsed += 60_000L
            packageName = "com.instagram.android"
            appKey = "instagram"
            foregroundSince = wall - 30_000L
        }

        fun tick(
            mobileDelta: Long? = 0L,
            wifiDelta: Long? = 0L,
            mobileAvailable: Boolean = true,
            wifiAvailable: Boolean = true,
            stepMillis: Long = 60_000L,
            mobileAbsolute: Long? = null,
            identity: String = this.identity,
            appKey: String = this.appKey,
            packageName: String = this.packageName,
            localDayStart: Long = dayStart
        ): NetworkActivityUpdate {
            wall += stepMillis
            elapsed += stepMillis
            this.identity = identity
            this.appKey = appKey
            this.packageName = packageName
            dayStart = localDayStart
            foregroundSince = minOf(foregroundSince, wall - stepMillis)
            if (mobileAbsolute != null) mobile = mobileAbsolute
            else mobileDelta?.let { mobile += it }
            wifiDelta?.let { wifi += it }

            val sample = NetworkActivityLogic.evaluate(
                previous = state,
                foregroundPackage = packageName,
                foregroundSinceWallMillis = foregroundSince,
                snapshot = snapshot(mobileAvailable, wifiAvailable),
                wallNowMillis = wall,
                elapsedNowMillis = elapsed,
                config = config,
                enabledStages = allStages
            )
            state = sample.state
            return sample
        }

        fun snapshot(
            mobileAvailable: Boolean = true,
            wifiAvailable: Boolean = true
        ) = NetworkActivitySnapshot(
            wallTimeMillis = wall,
            elapsedRealtimeMillis = elapsed,
            localDayStartMillis = dayStart,
            apps = listOf(
                NetworkActivityCounters(
                    key = appKey,
                    identity = identity,
                    packageNames = setOf(packageName),
                    mobileBytes = mobile.takeIf { mobileAvailable },
                    wifiBytes = wifi.takeIf { wifiAvailable }
                )
            )
        )
    }
}
