package app.unscroll.data.network

import android.app.AppOpsManager
import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Process
import android.os.SystemClock
import app.unscroll.data.local.preferences.MonitoredAppsPreferences
import java.util.Calendar

internal data class MonitoredAppUsage(
    val name: String,
    val packageName: String?,
    val installed: Boolean,
    val mobileBytes: Long?,
    val wifiBytes: Long?,
    val packageNames: Set<String> = emptySet(),
    val uidIdentity: String? = null
) {
    val key: String
        get() = when (name) {
            "TikTok" -> "tiktok"
            "Instagram" -> "instagram"
            "Facebook" -> "facebook"
            else -> ""
        }

    val totalBytes: Long?
        get() = if (mobileBytes != null && wifiBytes != null) mobileBytes + wifiBytes else null
}

internal data class UsageSnapshot(
    val apps: List<MonitoredAppUsage>,
    val sampledAtMillis: Long,
    val sampledAtElapsedRealtimeMillis: Long = 0L,
    val localDayStartMillis: Long = 0L
) {
    private val installedApps: List<MonitoredAppUsage>
        get() = apps.filter { it.installed }

    val hasInstalledApps: Boolean get() = installedApps.isNotEmpty()
    val mobileAvailable: Boolean
        get() = hasInstalledApps && installedApps.all { it.mobileBytes != null }
    val wifiAvailable: Boolean
        get() = hasInstalledApps && installedApps.all { it.wifiBytes != null }

    val mobileBytes: Long?
        get() = if (mobileAvailable) installedApps.sumOf { it.mobileBytes ?: 0L } else null
    val wifiBytes: Long?
        get() = if (wifiAvailable) installedApps.sumOf { it.wifiBytes ?: 0L } else null
    val totalBytes: Long?
        get() = if (mobileBytes != null && wifiBytes != null) mobileBytes!! + wifiBytes!! else null

    fun mobileBytesFor(appKeys: Set<String>): Long? = selectedBytes(appKeys) { it.mobileBytes }

    fun wifiBytesFor(appKeys: Set<String>): Long? = selectedBytes(appKeys) { it.wifiBytes }

    private fun selectedBytes(
        appKeys: Set<String>,
        value: (MonitoredAppUsage) -> Long?
    ): Long? {
        if (appKeys.isEmpty()) return null
        val selectedInstalled = apps.filter { it.installed && it.key in appKeys }
        if (selectedInstalled.isEmpty()) return null
        val values = selectedInstalled.map(value)
        return if (values.all { it != null }) values.sumOf { it ?: 0L } else null
    }

}

internal object NetworkUsageRepository {
    private data class Target(val name: String, val packageNames: List<String>)

    // Package visibility is limited to these known official and Lite variants.
    private val targets = listOf(
        Target("TikTok", listOf("com.zhiliaoapp.musically", "com.zhiliaoapp.musically.go", "com.ss.android.ugc.trill")),
        Target("Instagram", listOf("com.instagram.android", "com.instagram.lite")),
        Target("Facebook", listOf("com.facebook.katana", "com.facebook.lite"))
    )

    fun isMonitoredPackage(context: Context, packageName: String): Boolean =
        targets.firstOrNull { target -> packageName in target.packageNames }
            ?.let { target -> MonitoredAppsPreferences.isEnabled(context, target.preferenceKey()) }
            ?: false

    fun hasUsageAccess(context: Context): Boolean = runCatching {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        ) == AppOpsManager.MODE_ALLOWED
    }.getOrDefault(false)

    fun queryToday(context: Context): UsageSnapshot {
        check(hasUsageAccess(context)) { "Usage Access is not enabled." }
        val manager = context.getSystemService(Context.NETWORK_STATS_SERVICE) as? NetworkStatsManager
            ?: throw IllegalStateException("Android network statistics are unavailable.")
        val start = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = System.currentTimeMillis()
        val elapsedEnd = SystemClock.elapsedRealtime()

        val apps = targets
            .filter { MonitoredAppsPreferences.isEnabled(context, it.preferenceKey()) }
            .map { target ->
            val packages = target.packageNames.mapNotNull { packageName ->
                findUid(context, packageName)?.let { packageName to it }
            }
            if (packages.isEmpty()) {
                MonitoredAppUsage(target.name, null, false, 0L, 0L)
            } else {
                val uids = packages.map { it.second }.distinct()
                MonitoredAppUsage(
                    name = target.name,
                    packageName = packages.first().first,
                    installed = true,
                    mobileBytes = queryNetworkBytes(manager, ConnectivityManager.TYPE_MOBILE, uids, start, end),
                    wifiBytes = queryNetworkBytes(manager, ConnectivityManager.TYPE_WIFI, uids, start, end),
                    packageNames = packages.map { it.first }.toSet(),
                    uidIdentity = packages.sortedBy { it.first }
                        .joinToString(separator = "|") { "${it.first}:${it.second}" }
                )
            }
        }
        return UsageSnapshot(
            apps = apps,
            sampledAtMillis = end,
            sampledAtElapsedRealtimeMillis = elapsedEnd,
            localDayStartMillis = start
        )
    }

    private fun Target.preferenceKey(): String = when (name) {
        "TikTok" -> MonitoredAppsPreferences.TIKTOK
        "Instagram" -> MonitoredAppsPreferences.INSTAGRAM
        "Facebook" -> MonitoredAppsPreferences.FACEBOOK
        else -> ""
    }

    private fun findUid(context: Context, packageName: String): Int? = try {
        context.packageManager.getApplicationInfo(packageName, 0).uid
    } catch (_: PackageManager.NameNotFoundException) {
        null
    } catch (_: SecurityException) {
        null
    }

    @Suppress("DEPRECATION")
    private fun queryNetworkBytes(
        manager: NetworkStatsManager,
        networkType: Int,
        uids: List<Int>,
        start: Long,
        end: Long
    ): Long? {
        val targetUids = uids.toSet()
        return try {
            // A null subscriber ID combines all mobile subscriptions on Android 10+.
            val stats = manager.querySummary(networkType, null, start, end)
            try {
                var total = 0L
                val bucket = NetworkStats.Bucket()
                while (stats.hasNextBucket()) {
                    if (
                        stats.getNextBucket(bucket) &&
                        bucket.uid in targetUids &&
                        (Build.VERSION.SDK_INT < Build.VERSION_CODES.N ||
                            bucket.tag == NetworkStats.Bucket.TAG_NONE)
                    ) {
                        total += bucket.rxBytes + bucket.txBytes
                    }
                }
                total
            } finally {
                stats.close()
            }
        } catch (_: Exception) {
            // Fall back for Android builds that reject summary queries. Detail
            // queries use coarse buckets, so their totals can differ near bounds.
            try {
                targetUids.sumOf { uid -> queryUidBytes(manager, networkType, uid, start, end) }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun queryUidBytes(
        manager: NetworkStatsManager,
        networkType: Int,
        uid: Int,
        start: Long,
        end: Long
    ): Long {
        var total = 0L
        val stats = manager.queryDetailsForUid(networkType, null, start, end, uid)
        try {
            val bucket = NetworkStats.Bucket()
            while (stats.hasNextBucket()) {
                if (stats.getNextBucket(bucket)) {
                    total += bucket.rxBytes + bucket.txBytes
                }
            }
        } finally {
            stats.close()
        }
        return total
    }
}
