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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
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
import app.unscroll.ui.theme.GreenContainer
import app.unscroll.ui.theme.OnGreenContainer

@Composable
internal fun WifiNetworkLabel(paused: Boolean) {
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(context.hasWifiNamePermission())
    }
    var isWifiConnected by remember { mutableStateOf(false) }
    var wifiName by remember { mutableStateOf<String?>(null) }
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
            isWifiConnected = connectedToWifi
            wifiName = if (
                connectedToWifi &&
                hasLocationPermission &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            ) {
                (capabilities.transportInfo as? WifiInfo)
                    ?.ssid
                    ?.removeSurrounding("\"")
                    ?.takeUnless { it.isBlank() || it == "<unknown ssid>" }
            } else {
                null
            }
        }

        fun handleLost() {
            isWifiConnected = false
            wifiName = null
        }

        val callback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            createLocationAwareCallback(::updateNetwork, ::handleLost)
        } else {
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities
                ) = updateNetwork(networkCapabilities)

                override fun onLost(network: Network) = handleLost()
            }
        }

        try {
            val activeNetwork = connectivityManager.activeNetwork
            updateNetwork(
                activeNetwork?.let(connectivityManager::getNetworkCapabilities)
            )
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
            wifiName = null
        }

        onDispose {
            runCatching { connectivityManager.unregisterNetworkCallback(callback) }
        }
    }

    Surface(
        color = GreenContainer,
        modifier = Modifier.clickable {
            if (!hasLocationPermission) showPermissionInfo = true
        }
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WifiIcon(color = OnGreenContainer)
            Text(
                text = when {
                    paused -> "Paused"
                    !isWifiConnected -> "Not on Wi-Fi"
                    else -> wifiName ?: "Wi-Fi connected"
                },
                modifier = Modifier
                    .widthIn(max = 128.dp)
                    .basicMarquee(velocity = 18.dp),
                color = OnGreenContainer,
                fontSize = 12.sp,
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

private fun Context.hasWifiNamePermission(): Boolean =
    ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
