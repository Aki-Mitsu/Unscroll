package app.unscroll.ui.dashboard

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import app.unscroll.ui.settings.SettingsGlyph
import app.unscroll.ui.theme.GreenContainer
import app.unscroll.ui.theme.OnGreenContainer

@Composable
internal fun WifiNetworkLabel(showNetworkPrefix: Boolean = false) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(context.hasWifiNamePermission())
    }
    var isWifiConnected by remember { mutableStateOf(false) }
    var isCellularConnected by remember { mutableStateOf(false) }
    var wifiName by remember { mutableStateOf<String?>(null) }
    var wifiBand by remember { mutableStateOf<String?>(null) }
    var showPermissionInfo by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission =
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    DisposableEffect(context, hasLocationPermission) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun updateNetwork(capabilities: NetworkCapabilities?) {
            val connectedToWifi =
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val connectedToCellular =
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            isWifiConnected = connectedToWifi
            isCellularConnected = connectedToCellular
            val wifiInfo = if (
                connectedToWifi &&
                hasLocationPermission &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            ) capabilities.transportInfo as? WifiInfo else null
            wifiName = wifiInfo?.ssid
                ?.removeSurrounding("\"")
                ?.takeUnless { it.isBlank() || it == "<unknown ssid>" }
            wifiBand = wifiInfo?.frequency?.let(::wifiBandLabel)
        }

        fun refreshActiveNetwork() {
            updateNetwork(
                connectivityManager.activeNetwork?.let(connectivityManager::getNetworkCapabilities)
            )
        }

        val callback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            createLocationAwareCallback({ refreshActiveNetwork() }, { refreshActiveNetwork() })
        } else {
            object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) = refreshActiveNetwork()

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) = refreshActiveNetwork()

                override fun onLost(network: Network) = refreshActiveNetwork()
            }
        }

        try {
            refreshActiveNetwork()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                connectivityManager.registerDefaultNetworkCallback(callback)
            } else {
                connectivityManager.registerNetworkCallback(
                    NetworkRequest.Builder()
                        .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        .build(),
                    callback
                )
            }
        } catch (_: SecurityException) {
            isWifiConnected = false
            isCellularConnected = false
            wifiName = null
            wifiBand = null
        }

        onDispose {
            runCatching { connectivityManager.unregisterNetworkCallback(callback) }
        }
    }

    val labelColor = if (showNetworkPrefix) HomeBlue else OnGreenContainer
    Surface(
        color = if (showNetworkPrefix) HomeBlueTint else GreenContainer,
        shape = if (showNetworkPrefix) CircleShape else androidx.compose.ui.graphics.RectangleShape,
        modifier = Modifier.clickable {
            if (isWifiConnected && !hasLocationPermission) showPermissionInfo = true
        }
    ) {
        Row(
            Modifier.padding(
                horizontal = if (showNetworkPrefix) 10.dp else 8.dp,
                vertical = if (showNetworkPrefix) 7.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isWifiConnected || isCellularConnected) {
                SettingsGlyph(
                    if (isWifiConnected) "wifi" else "cellular",
                    labelColor,
                    Modifier.size(18.dp)
                )
            }
            Text(
                text = when {
                    isWifiConnected && showNetworkPrefix && wifiName != null ->
                        "Wi-Fi: $wifiName" + (wifiBand?.let { " ($it)" } ?: "")
                    isWifiConnected -> "Wi-Fi connected"
                    isCellularConnected -> "Cellular Data"
                    else -> "No Connection"
                },
                modifier = Modifier
                    .widthIn(max = 128.dp)
                    .basicMarquee(velocity = 18.dp),
                color = labelColor,
                fontSize = if (showNetworkPrefix) 11.sp else 12.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }

    if (showPermissionInfo) {
        AlertDialog(
            onDismissRequest = { showPermissionInfo = false },
            title = { Text("Show Wi-Fi name?") },
            text = {
                Text(
                    "Android requires location permission to read the connected Wi-Fi name. " +
                        "Unscroll uses it only for this label and does not collect or store your location."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showPermissionInfo = false
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionInfo = false }) {
                    Text("Not now")
                }
            }
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun createLocationAwareCallback(
    onCapabilitiesChanged: (NetworkCapabilities) -> Unit,
    onLost: () -> Unit
): ConnectivityManager.NetworkCallback =
    object : ConnectivityManager.NetworkCallback(
        ConnectivityManager.NetworkCallback.FLAG_INCLUDE_LOCATION_INFO
    ) {
        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) = onCapabilitiesChanged(networkCapabilities)

        override fun onLost(network: Network) = onLost()
    }

private fun wifiBandLabel(frequencyMhz: Int): String? = when (frequencyMhz) {
    in 2_400..2_500 -> "2.4 GHz"
    in 4_900..5_900 -> "5 GHz"
    in 5_925..7_125 -> "6 GHz"
    else -> null
}

private fun Context.hasWifiNamePermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
