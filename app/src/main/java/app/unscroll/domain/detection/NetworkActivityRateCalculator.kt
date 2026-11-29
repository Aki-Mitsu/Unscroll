package app.unscroll.domain.detection

/**
 * Calculates best-effort rates from cumulative mobile and Wi-Fi counters.
 * A zero delta alone is treated as UNKNOWN because Android may defer updates.
 */
internal object NetworkActivityRateCalculator {
    private const val THRESHOLD_BYTES_PER_MINUTE = 200L * 1024L

    private data class CounterRate(
        val deltaBytes: Long,
        val startElapsedMillis: Long,
        val endElapsedMillis: Long
    )

    fun classify(
        app: NetworkActivityCounters,
        baseline: NetworkAppBaseline?,
        snapshot: NetworkActivitySnapshot,
        maxFreshWindowMillis: Long
    ): Pair<NetworkActivityClassification, NetworkActiveWindow?> {
        if (baseline == null || baseline.identity != app.identity ||
            baseline.localDayStartMillis != snapshot.localDayStartMillis
        ) return NetworkActivityClassification.UNKNOWN to null

        val mobile = counterWindow(
            baseline.mobile, app.mobileBytes, snapshot.elapsedRealtimeMillis, maxFreshWindowMillis
        )
        val wifi = counterWindow(
            baseline.wifi, app.wifiBytes, snapshot.elapsedRealtimeMillis, maxFreshWindowMillis
        )
        val valid = listOfNotNull(mobile, wifi)
        if (valid.isEmpty()) return NetworkActivityClassification.UNKNOWN to null

        val aligned = mobile != null && wifi != null &&
            mobile.startElapsedMillis == wifi.startElapsedMillis
        val selected: List<CounterRate>
        val totalBytes: Long
        if (aligned) {
            val mobileRate = mobile
            val wifiRate = wifi
            selected = listOf(mobileRate, wifiRate)
            totalBytes = saturatingAdd(mobileRate.deltaBytes, wifiRate.deltaBytes)
            if (totalBytes == 0L) return NetworkActivityClassification.UNKNOWN to null
        } else {
            // If both sources have readings but their windows differ, summing would
            // overlap time. Rebaseline and wait for aligned windows instead.
            if (mobile != null && wifi != null) {
                return NetworkActivityClassification.UNKNOWN to null
            }
            val knownRate = mobile ?: wifi
                ?: return NetworkActivityClassification.UNKNOWN to null
            if (ratePerMinute(knownRate) < THRESHOLD_BYTES_PER_MINUTE) {
                return NetworkActivityClassification.UNKNOWN to null
            }
            selected = listOf(knownRate)
            totalBytes = knownRate.deltaBytes
        }

        val start = selected.minOf { it.startElapsedMillis }
        val duration = snapshot.elapsedRealtimeMillis - start
        if (duration <= 0L) return NetworkActivityClassification.UNKNOWN to null
        val rate = totalBytes.toDouble() * 60_000.0 / duration.toDouble()
        val classification = if (rate >= THRESHOLD_BYTES_PER_MINUTE) {
            NetworkActivityClassification.ACTIVE
        } else {
            NetworkActivityClassification.INACTIVE
        }
        if (classification != NetworkActivityClassification.ACTIVE) return classification to null
        return classification to NetworkActiveWindow(
            appKey = app.key,
            startElapsedMillis = start,
            endElapsedMillis = snapshot.elapsedRealtimeMillis,
            startWallMillis = snapshot.wallTimeMillis - duration,
            durationMillis = duration
        )
    }

    fun updateBaselines(
        previous: Map<String, NetworkAppBaseline>,
        snapshot: NetworkActivitySnapshot
    ): Map<String, NetworkAppBaseline> =
        snapshot.apps.filter { it.key.isNotBlank() && it.identity.isNotBlank() }
            .associate { app ->
                val old = previous[app.key]
                val compatible = old != null &&
                    old.identity == app.identity &&
                    old.localDayStartMillis == snapshot.localDayStartMillis
                app.key to NetworkAppBaseline(
                    identity = app.identity,
                    localDayStartMillis = snapshot.localDayStartMillis,
                    mobile = nextPoint(if (compatible) old?.mobile else null, app.mobileBytes, snapshot.elapsedRealtimeMillis),
                    wifi = nextPoint(if (compatible) old?.wifi else null, app.wifiBytes, snapshot.elapsedRealtimeMillis)
                )
            }

    fun stateWithFreshBaselines(snapshot: NetworkActivitySnapshot): NetworkSessionState {
        val baselines = snapshot.apps.filter { it.key.isNotBlank() && it.identity.isNotBlank() }
            .associate { app ->
                app.key to NetworkAppBaseline(
                    identity = app.identity,
                    localDayStartMillis = snapshot.localDayStartMillis,
                    mobile = app.mobileBytes?.takeIf { it >= 0L }?.let {
                        NetworkCounterPoint(it, snapshot.elapsedRealtimeMillis)
                    },
                    wifi = app.wifiBytes?.takeIf { it >= 0L }?.let {
                        NetworkCounterPoint(it, snapshot.elapsedRealtimeMillis)
                    }
                )
            }
        return NetworkSessionState(
            baselines = baselines,
            lastSnapshotWallMillis = snapshot.wallTimeMillis,
            lastSnapshotElapsedMillis = snapshot.elapsedRealtimeMillis,
            lastDayStartMillis = snapshot.localDayStartMillis
        )
    }

    private fun counterWindow(
        previous: NetworkCounterPoint?,
        currentBytes: Long?,
        currentElapsed: Long,
        maxFreshWindowMillis: Long
    ): CounterRate? {
        if (previous == null || currentBytes == null || currentBytes < 0L) return null
        val elapsed = currentElapsed - previous.elapsedRealtimeMillis
        if (elapsed <= 0L || elapsed > maxFreshWindowMillis || currentBytes < previous.bytes) return null
        return CounterRate(currentBytes - previous.bytes, previous.elapsedRealtimeMillis, currentElapsed)
    }

    private fun nextPoint(
        previous: NetworkCounterPoint?,
        currentBytes: Long?,
        currentElapsed: Long
    ): NetworkCounterPoint? {
        if (currentBytes == null || currentBytes < 0L) return previous
        // Successful reads rebase even on a decrease; that interval is discarded.
        return NetworkCounterPoint(currentBytes, currentElapsed)
    }

    private fun ratePerMinute(rate: CounterRate): Double =
        rate.deltaBytes.toDouble() * 60_000.0 /
            (rate.endElapsedMillis - rate.startElapsedMillis).toDouble()

    private fun saturatingAdd(left: Long, right: Long): Long =
        if (Long.MAX_VALUE - left < right) Long.MAX_VALUE else left + right
}
