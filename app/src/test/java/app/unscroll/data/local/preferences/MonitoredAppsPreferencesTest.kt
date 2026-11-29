package app.unscroll.data.local.preferences

import app.unscroll.data.network.ForegroundAppSample
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

internal class MonitoredAppsPreferencesTest {
    @Test
    fun supportedPackagesAreClassifiedWhenTheirAppIsEnabled() {
        val enabled = setOf(
            MonitoredAppsPreferences.TIKTOK,
            MonitoredAppsPreferences.INSTAGRAM,
            MonitoredAppsPreferences.FACEBOOK
        )

        MonitoredAppsPreferences.allKeys
            .flatMap(MonitoredAppsPreferences::packageNamesFor)
            .forEach { packageName ->
                assertEquals(
                    "Expected supported-and-enabled classification for a known package",
                    MonitoredPackageClassification.SUPPORTED_AND_ENABLED,
                    MonitoredAppsPreferences.classifyPackage(packageName, enabled)
                )
            }
    }

    @Test
    fun supportedPackageIsReportedDisabledWhenItsPreferenceIsOff() {
        assertEquals(
            MonitoredPackageClassification.SUPPORTED_BUT_DISABLED,
            MonitoredAppsPreferences.classifyPackage(
                "com.facebook.katana",
                setOf(MonitoredAppsPreferences.TIKTOK, MonitoredAppsPreferences.INSTAGRAM)
            )
        )
    }

    @Test
    fun unknownPackageIsReportedUnlistedWithoutExposingItsName() {
        assertEquals(
            MonitoredPackageClassification.UNLISTED,
            MonitoredAppsPreferences.classifyPackage(
                "some.unrelated.package",
                MonitoredAppsPreferences.allKeys.toSet()
            )
        )
    }

    @Test
    fun nullPackageIsReportedAsNoForeground() {
        assertEquals(
            MonitoredPackageClassification.NO_FOREGROUND,
            MonitoredAppsPreferences.classifyPackage(null, MonitoredAppsPreferences.allKeys.toSet())
        )
    }

    @Test
    fun unavailableForegroundResultIsNotTreatedAsAvailableOrMatched() {
        val unavailable = ForegroundAppSample(
            packageName = null,
            foregroundSinceMillis = 0L,
            classification = MonitoredPackageClassification.UNAVAILABLE,
            stateSource = "unavailable",
            unavailableReason = "usage_access_unavailable"
        )

        assertFalse(unavailable.available)
        assertFalse(unavailable.trackedAppInForeground)
    }
}
