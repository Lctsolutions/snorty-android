package com.example.snorty

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.snorty.ui.animation.StaggeredItemEntrance
import com.example.snorty.ui.animation.bounceClick
import com.example.snorty.ui.animation.shimmerBrush
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

fun isLocationEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        locationManager.isLocationEnabled
    } else {
        val mode = Settings.Secure.getInt(context.contentResolver, Settings.Secure.LOCATION_MODE, Settings.Secure.LOCATION_MODE_OFF)
        mode != Settings.Secure.LOCATION_MODE_OFF
    }
}

data class WifiNetwork(
    val ssid: String,
    val bssid: String,
    val capabilities: String,
    val level: Int,
    val frequency: Int,
    val channelWidth: Int,
    val timestamp: Long
)

// Helper logic for custom GNXS password
fun buildHybridPassword(mac: String, ssid: String): String {
    val cleanedMac = mac.replace(":", "").uppercase()
    val first6Mac = if (cleanedMac.length >= 6) cleanedMac.take(6) else cleanedMac
    val last6Ssid = if (ssid.length >= 6) ssid.takeLast(6).uppercase() else ssid.uppercase()
    return first6Mac + last6Ssid
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun WifiScannerScreen(
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    val repository = remember { KnownSmellRepository(context) }
    
    var wifiList by remember { mutableStateOf<List<WifiNetwork>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    
    // Load rules
    var rules by remember { mutableStateOf(repository.getRules()) }
    LaunchedEffect(Unit) {
        rules = repository.getRules()
    }

    val permissionsList = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(
                Manifest.permission.NEARBY_WIFI_DEVICES,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        } else {
            listOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    val permissionsState = rememberMultiplePermissionsState(permissions = permissionsList)

    DisposableEffect(Unit) {
        val wifiScanReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == WifiManager.SCAN_RESULTS_AVAILABLE_ACTION) {
                    isScanning = false
                    try {
                        wifiList = wifiManager.scanResults.map {
                            WifiNetwork(
                                ssid = it.SSID,
                                bssid = it.BSSID,
                                capabilities = it.capabilities,
                                level = it.level,
                                frequency = it.frequency,
                                channelWidth = it.channelWidth,
                                timestamp = it.timestamp
                            )
                        }
                    } catch (e: SecurityException) {
                        e.printStackTrace()
                    }
                }
            }
        }

        val intentFilter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(wifiScanReceiver, intentFilter, Context.RECEIVER_EXPORTED)
        } else {
            context.registerReceiver(wifiScanReceiver, intentFilter)
        }

        onDispose {
            context.unregisterReceiver(wifiScanReceiver)
        }
    }

    LaunchedEffect(permissionsState.allPermissionsGranted) {
        if (permissionsState.allPermissionsGranted) {
            isScanning = true
            try {
                wifiManager.startScan()
                wifiList = wifiManager.scanResults.map {
                    WifiNetwork(
                        ssid = it.SSID,
                        bssid = it.BSSID,
                        capabilities = it.capabilities,
                        level = it.level,
                        frequency = it.frequency,
                        channelWidth = it.channelWidth,
                        timestamp = it.timestamp
                    )
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        } else {
            wifiList = emptyList()
        }
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Scanner", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier.bounceClick()
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            if (permissionsState.allPermissionsGranted) {
                FloatingActionButton(
                    onClick = {
                        isScanning = true
                        try {
                            wifiManager.startScan()
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    },
                    modifier = Modifier.bounceClick()
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Scan")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            if (permissionsState.allPermissionsGranted) {
                if (isScanning && wifiList.isEmpty()) {
                    // Modern Skeleton Shimmer Loading State
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        items(5) {
                            NetworkSkeletonCard()
                        }
                    }
                } else if (wifiList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No networks found yet.\nTap refresh to scan.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val sortedList = remember(wifiList, rules) {
                        wifiList.sortedByDescending { network ->
                            val matchedRule = rules.find {
                                if (it.matchType == MatchType.EXACT) network.ssid == it.ssidModifier
                                else network.ssid.startsWith(it.ssidModifier, ignoreCase = true)
                            }
                            (if (matchedRule != null) 1000 else 0) + network.level
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        itemsIndexed(sortedList, key = { _, item -> item.bssid }) { index, network ->
                            val matchedRule = rules.find {
                                if (it.matchType == MatchType.EXACT) network.ssid == it.ssidModifier
                                else network.ssid.startsWith(it.ssidModifier, ignoreCase = true)
                            }
                            StaggeredItemEntrance(index = index) {
                                NetworkCard(network = network, matchedRule = matchedRule)
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.WifiOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Location permission is required\nfor Wi-Fi scanning.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { permissionsState.launchMultiplePermissionRequest() },
                            modifier = Modifier.bounceClick()
                        ) {
                            Text("Grant Permission")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NetworkSkeletonCard() {
    val brush = shimmerBrush()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(brush)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth(0.4f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(brush)
                )
            }
        }
    }
}

@Composable
fun NetworkCard(network: WifiNetwork, matchedRule: KnownSmellRule?) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowColor by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
        targetValue = MaterialTheme.colorScheme.primary,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowColor"
    )

    val isKnown = matchedRule != null
    val borderColor = if (isKnown) glowColor else Color.Transparent
    val borderWidth = if (isKnown) 2.dp else 0.dp
    
    val wifiConnectionManager = remember { WifiConnectionManager(context) }
    var connectionStatus by remember { mutableStateOf("") }

    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rotationAngle"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(scaleDown = 0.98f) { expanded = !expanded }
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isKnown) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(borderWidth, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isKnown) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val level = WifiManager.calculateSignalLevel(network.level, 4)
                val signalColor = when (level) {
                    0, 1 -> MaterialTheme.colorScheme.error
                    2 -> Color(0xFFFFA000) // Orange
                    else -> MaterialTheme.colorScheme.primary
                }
                
                Icon(
                    imageVector = if (level > 0) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = "Signal",
                    tint = signalColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    val ssidName = if (network.ssid.isBlank()) "<Hidden SSID>" else network.ssid
                    Text(
                        text = ssidName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isKnown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = network.bssid.uppercase(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (isKnown) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Known Smell",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.rotate(rotationAngle)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)
                ),
                exit = shrinkVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                )
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Router Details", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    DetailRow("Frequency", "${network.frequency} MHz")
                    DetailRow("Capabilities", network.capabilities)
                    DetailRow("Signal Level", "${network.level} dBm")
                    
                    if (matchedRule != null) {
                        Spacer(modifier = Modifier.height(16.dp))

                        if (connectionStatus.isNotEmpty()) {
                            Text(
                                text = connectionStatus,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Button(
                            onClick = {
                                if (!isLocationEnabled(context)) {
                                    connectionStatus = "Please turn on GPS/Location first."
                                    val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                                    context.startActivity(intent)
                                    return@Button
                                }
                                
                                val generatedPassword = if (matchedRule.passwordAction == PasswordAction.STATIC) {
                                    matchedRule.staticPassword
                                } else {
                                    buildHybridPassword(network.bssid, network.ssid)
                                }
                                
                                wifiConnectionManager.connectToWifi(network.ssid, generatedPassword)
                                connectionStatus = "System Connect Dialog Opened"
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .bounceClick(),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Snorty Agent (Instant Connect)", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false), textAlign = TextAlign.End)
    }
}
