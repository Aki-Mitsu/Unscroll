package app.unscroll.domain.detection

/**
 * Pure session state machine over cumulative NetworkStats counters.
 * NetworkStatsManager is best-effort, delayed/bucketed data, not real-time scrolling.
 */
internal object NetworkActivityLogic {
    const val GENTLE_REMINDER = "gentle_reminder_enabled"
    const val FOCUS_ALARM = "focus_alarm_enabled"
    const val BREAK_PROMPT = "break_prompt_enabled"
    private const val MIN_SAMPLE_TOLERANCE_MILLIS = 15_000L

    fun evaluate(
        previous: NetworkSessionState,
        foregroundPackage: String?,
        foregroundSinceWallMillis: Long,
        snapshot: NetworkActivitySnapshot?,
        wallNowMillis: Long,
        elapsedNowMillis: Long,
        config: DetectionConfig,
        enabledStages: Set<String>,
        diagnostic: ((String) -> Unit)? = null
    ): NetworkActivityUpdate {
        val idleGapMillis = config.idleGapMinutes.coerceAtLeast(1) * 60_000L
        val sampleIntervalMillis = config.samplingIntervalSeconds.coerceAtLeast(1) * 1_000L

        if (previous.migrationPending) {
            val age = wallNowMillis - previous.legacyLastActiveWallMillis
            val preserveLegacyMask = foregroundPackage != null &&
                previous.legacyLastActiveWallMillis > 0L &&
                age in 0..idleGapMillis
            val baselineState = if (snapshot == null) NetworkSessionState()
                else NetworkActivityRateCalculator.stateWithFreshBaselines(snapshot)
            diagnostic?.invoke(
                "classification=UNKNOWN reason=initial_session_state_migration " +
                    "foregroundTracked=${foregroundPackage != null} preserveLegacyStages=$preserveLegacyMask"
            )
            val migrated = baselineState.copy(
                lastForegroundPackage = foregroundPackage,
                migrationPending = false,
                firedStagesMask = if (preserveLegacyMask) previous.firedStagesMask else 0,
                migrationMaskUntilElapsedMillis = if (preserveLegacyMask) {
                    elapsedNowMillis + (idleGapMillis - age)
                } else 0L
            )
            return updateFor(migrated, NetworkActivityClassification.UNKNOWN, elapsedNowMillis, idleGapMillis)
        }

        var state = previous
        if (
            elapsedNowMillis < state.lastSnapshotElapsedMillis ||
            elapsedNowMillis < state.lastConfirmedElapsedMillis
        ) {
            diagnostic?.invoke(
                "session reset reason=monotonic_clock_reset elapsedNowMs=$elapsedNowMillis"
            )
            state = NetworkSessionState()
        }

        if (state.lastConfirmedElapsedMillis > 0L &&
            elapsedNowMillis - state.lastConfirmedElapsedMillis > idleGapMillis
        ) {
            diagnostic?.invoke(
                "session expired reason=idle_gap elapsedSinceConfirmedMs=" +
                    "${elapsedNowMillis - state.lastConfirmedElapsedMillis}"
            )
            state = clearSession(state)
        }
        if (state.migrationMaskUntilElapsedMillis > 0L &&
            elapsedNowMillis > state.migrationMaskUntilElapsedMillis &&
            state.lastConfirmedElapsedMillis == 0L
        ) {
            state = state.copy(firedStagesMask = 0, migrationMaskUntilElapsedMillis = 0L)
        }
        val pending = state.pendingWindow
        if (pending != null && elapsedNowMillis - pending.endElapsedMillis > idleGapMillis) {
            diagnostic?.invoke(
                "confirmation=cleared reason=pending_window_exceeded_idle_gap " +
                    "pendingEndElapsedMs=${pending.endElapsedMillis}"
            )
            state = state.copy(pendingWindow = null, activeRunConfirmed = false)
        }

        if (snapshot == null) {
            diagnostic?.invoke("classification=UNKNOWN reason=network_snapshot_unavailable")
            state = state.copy(
                pendingWindow = null,
                activeRunConfirmed = false,
                lastForegroundPackage = foregroundPackage
            )
            return updateFor(state, NetworkActivityClassification.UNKNOWN, elapsedNowMillis, idleGapMillis)
        }

        val sampleElapsed = snapshot.elapsedRealtimeMillis
        if (sampleElapsed <= 0L || sampleElapsed <= state.lastSnapshotElapsedMillis) {
            diagnostic?.invoke(
                "classification=UNKNOWN reason=invalid_or_duplicate_snapshot " +
                    "sampleElapsedMs=$sampleElapsed priorElapsedMs=${state.lastSnapshotElapsedMillis}"
            )
            state = state.copy(
                pendingWindow = null,
                activeRunConfirmed = false,
                lastForegroundPackage = foregroundPackage
            )
            return updateFor(state, NetworkActivityClassification.UNKNOWN, elapsedNowMillis, idleGapMillis)
        }

        val dayChanged = state.lastDayStartMillis != 0L &&
            state.lastDayStartMillis != snapshot.localDayStartMillis
        val samplingCompatibleWithIdleGap = sampleIntervalMillis < idleGapMillis
        val tolerance = maxOf(MIN_SAMPLE_TOLERANCE_MILLIS, sampleIntervalMillis / 2L)
        val maxFreshWindowMillis = sampleIntervalMillis + tolerance
        val snapshotTooOld = elapsedNowMillis - sampleElapsed > maxFreshWindowMillis
        val previousSampleWall = state.lastSnapshotWallMillis
        val stableForeground = foregroundPackage != null &&
            foregroundPackage == state.lastForegroundPackage &&
            previousSampleWall > 0L &&
            foregroundSinceWallMillis in 1..previousSampleWall &&
            snapshot.wallTimeMillis >= previousSampleWall &&
            snapshot.wallTimeMillis - previousSampleWall <= maxFreshWindowMillis

        val activeApp = foregroundPackage?.let { packageName ->
            snapshot.apps.firstOrNull { app ->
                app.key.isNotBlank() && packageName in app.packageNames && app.identity.isNotBlank()
            }
        }

        val priorBaselines = if (dayChanged) emptyMap() else state.baselines
        val updatedBaselines = NetworkActivityRateCalculator.updateBaselines(priorBaselines, snapshot)
        var classification = NetworkActivityClassification.UNKNOWN
        var activeWindow: NetworkActiveWindow? = null

        if (
            samplingCompatibleWithIdleGap &&
            !snapshotTooOld &&
            !dayChanged &&
            stableForeground &&
            activeApp != null
        ) {
            val result = NetworkActivityRateCalculator.classify(
                app = activeApp,
                baseline = priorBaselines[activeApp.key],
                snapshot = snapshot,
                maxFreshWindowMillis = maxFreshWindowMillis,
                thresholdBytesPerMinute = config.activityThresholdKbPerMinute.coerceIn(50, 1_000) * 1024L,
                diagnostic = diagnostic
            )
            classification = result.first
            activeWindow = result.second
        } else {
            val reasons = buildList {
                if (!samplingCompatibleWithIdleGap) add("sampling_interval_not_shorter_than_idle_gap")
                if (snapshotTooOld) add("snapshot_stale")
                if (dayChanged) add("local_day_changed")
                if (!stableForeground) add("foreground_not_stable_across_window")
                if (activeApp == null) add("no_matching_installed_monitored_app")
            }.joinToString()
            diagnostic?.invoke(
                "classification=UNKNOWN reason=$reasons foregroundMatched=${activeApp != null} " +
                    "stableForeground=$stableForeground snapshotTooOld=$snapshotTooOld"
            )
        }

        state = state.copy(
            baselines = updatedBaselines,
            lastSnapshotWallMillis = snapshot.wallTimeMillis,
            lastSnapshotElapsedMillis = sampleElapsed,
            lastDayStartMillis = snapshot.localDayStartMillis,
            lastForegroundPackage = foregroundPackage
        )

        if (classification != NetworkActivityClassification.ACTIVE || activeWindow == null) {
            diagnostic?.invoke(
                "confirmation=cleared classification=$classification reason=window_not_active_or_valid"
            )
            state = state.copy(pendingWindow = null, activeRunConfirmed = false)
            return updateFor(state, classification, elapsedNowMillis, idleGapMillis)
        }

        val contiguousPriorWindow = state.pendingWindow?.takeIf { pendingWindow ->
            pendingWindow.appKey == activeWindow.appKey &&
                pendingWindow.endElapsedMillis == activeWindow.startElapsedMillis
        }
        if (contiguousPriorWindow == null) {
            diagnostic?.invoke(
                "confirmation=pending app=${activeWindow.appKey} " +
                    "windowMs=${activeWindow.durationMillis} reason=awaiting_second_contiguous_active_window"
            )
            state = state.copy(pendingWindow = activeWindow, activeRunConfirmed = false)
            return updateFor(state, NetworkActivityClassification.ACTIVE, elapsedNowMillis, idleGapMillis)
        }

        val creditedMillis = if (state.activeRunConfirmed) {
            activeWindow.durationMillis
        } else {
            saturatingAdd(contiguousPriorWindow.durationMillis, activeWindow.durationMillis)
        }
        diagnostic?.invoke(
            "confirmation=confirmed app=${activeWindow.appKey} " +
                "creditedMillis=$creditedMillis previousConfirmedMillis=${state.confirmedActiveMillis}"
        )
        var mask = state.firedStagesMask
        val preserveMigratedMask = state.migrationMaskUntilElapsedMillis > 0L &&
            elapsedNowMillis <= state.migrationMaskUntilElapsedMillis
        if (state.confirmedActiveMillis == 0L && !preserveMigratedMask) mask = 0
        val activeMillis = saturatingAdd(state.confirmedActiveMillis, creditedMillis)
        val startedAt = if (state.confirmedActiveMillis == 0L) {
            contiguousPriorWindow.startElapsedMillis
        } else state.sessionStartedElapsedMillis

        val triggered = mutableListOf<String>()
        listOf(
            Triple(15, GENTLE_REMINDER, 1),
            Triple(25, FOCUS_ALARM, 2),
            Triple(35, BREAK_PROMPT, 4)
        ).forEach { (minutes, preference, bit) ->
            if (
                preference in enabledStages &&
                activeMillis >= minutes * 60_000L &&
                mask and bit == 0
            ) {
                triggered += preference
                mask = mask or bit
            }
        }

        state = state.copy(
            confirmedActiveMillis = activeMillis,
            sessionStartedElapsedMillis = startedAt,
            lastConfirmedElapsedMillis = activeWindow.endElapsedMillis,
            lastConfirmedWallMillis = snapshot.wallTimeMillis,
            firedStagesMask = mask,
            pendingWindow = activeWindow,
            activeRunConfirmed = true,
            migrationMaskUntilElapsedMillis = 0L
        )
        diagnostic?.invoke(
            "session state classification=ACTIVE sessionActive=${elapsedNowMillis >= activeWindow.endElapsedMillis && elapsedNowMillis - activeWindow.endElapsedMillis <= idleGapMillis} " +
                "confirmedActiveMillis=$activeMillis sessionMinutes=${minutes(activeMillis)} " +
                "pendingWindow=true activeRunConfirmed=true"
        )
        return NetworkActivityUpdate(
            state = state,
            classification = NetworkActivityClassification.ACTIVE,
            sessionMinutes = minutes(activeMillis),
            active = elapsedNowMillis >= activeWindow.endElapsedMillis &&
                elapsedNowMillis - activeWindow.endElapsedMillis <= idleGapMillis,
            triggeredStages = triggered
        )
    }

    private fun clearSession(state: NetworkSessionState): NetworkSessionState = state.copy(
        confirmedActiveMillis = 0L,
        sessionStartedElapsedMillis = 0L,
        lastConfirmedElapsedMillis = 0L,
        lastConfirmedWallMillis = 0L,
        firedStagesMask = 0,
        pendingWindow = null,
        activeRunConfirmed = false,
        migrationMaskUntilElapsedMillis = 0L
    )

    private fun updateFor(
        state: NetworkSessionState,
        classification: NetworkActivityClassification,
        elapsedNowMillis: Long,
        idleGapMillis: Long
    ): NetworkActivityUpdate {
        val active = state.lastConfirmedElapsedMillis > 0L &&
            elapsedNowMillis >= state.lastConfirmedElapsedMillis &&
            elapsedNowMillis - state.lastConfirmedElapsedMillis <= idleGapMillis
        return NetworkActivityUpdate(
            state = state,
            classification = classification,
            sessionMinutes = minutes(state.confirmedActiveMillis),
            active = active,
            triggeredStages = emptyList()
        )
    }

    private fun minutes(millis: Long): Int =
        (millis / 60_000L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()

    private fun saturatingAdd(left: Long, right: Long): Long =
        if (Long.MAX_VALUE - left < right) Long.MAX_VALUE else left + right
}
