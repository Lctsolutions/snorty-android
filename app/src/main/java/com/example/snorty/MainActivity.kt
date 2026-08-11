package com.example.snorty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.snorty.ui.animation.bounceClick
import com.example.snorty.ui.theme.AccentColor
import com.example.snorty.ui.theme.SnortyTheme
import com.example.snorty.ui.theme.SnortyThemeMode
import com.example.snorty.ui.theme.ThemeRepository

class MainActivity : ComponentActivity() {

    override fun onStart() {
        super.onStart()
        // Auto Turn On Wi-Fi and Location on App Launch
        try {
            val wifiManager = applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
            wifiManager.isWifiEnabled = true
        } catch (e: Exception) { e.printStackTrace() }

        try {
            // Attempt root shell location and wifi enable
            Runtime.getRuntime().exec(arrayOf("su", "-c", "svc wifi enable"))
            Runtime.getRuntime().exec(arrayOf("su", "-c", "settings put secure location_mode 3"))
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onStop() {
        super.onStop()
        // Auto Turn Off Location on App Exit / Pause
        try {
            Runtime.getRuntime().exec(arrayOf("su", "-c", "settings put secure location_mode 0"))
        } catch (e: Exception) { e.printStackTrace() }

        val connectivityManager = applicationContext.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        val isWifiConnected = capabilities?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
        
        if (!isWifiConnected) {
            try {
                val wifiManager = applicationContext.getSystemService(android.content.Context.WIFI_SERVICE) as android.net.wifi.WifiManager
                wifiManager.isWifiEnabled = false
            } catch (e: Exception) { e.printStackTrace() }
            try {
                Runtime.getRuntime().exec(arrayOf("su", "-c", "svc wifi disable"))
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themeRepo = remember { ThemeRepository(context) }
            
            var themeMode by remember { mutableStateOf(themeRepo.themeMode) }
            var accentColor by remember { mutableStateOf(themeRepo.accentColor) }

            SnortyTheme(themeMode = themeMode, accentColor = accentColor, dynamicColor = false) {
                val navController = rememberNavController()
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStackEntry?.destination?.route

                val springSpec = remember {
                    spring<Float>(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                }

                Scaffold(
                    bottomBar = {
                        if (currentRoute == "scanner" || currentRoute == "wardrive") {
                            NavigationBar {
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.List, contentDescription = "Scanner") },
                                    label = { Text("Scanner") },
                                    selected = currentRoute == "scanner",
                                    onClick = {
                                        navController.navigate("scanner") {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    modifier = Modifier.bounceClick()
                                )
                                NavigationBarItem(
                                    icon = { Icon(Icons.Default.CompassCalibration, contentDescription = "Wardrive") },
                                    label = { Text("Wardrive") },
                                    selected = currentRoute == "wardrive",
                                    onClick = {
                                        navController.navigate("wardrive") {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    modifier = Modifier.bounceClick()
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "scanner",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("scanner") {
                            WifiScannerScreen(
                                onNavigateToSettings = { navController.navigate("settings") }
                            )
                        }
                        composable("wardrive") {
                            WardriveScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            "settings",
                            enterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(animationSpec = springSpec)
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeOut(animationSpec = springSpec)
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(animationSpec = springSpec)
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeOut(animationSpec = springSpec)
                            }
                        ) {
                            SettingsScreen(
                                themeMode = themeMode,
                                accentColor = accentColor,
                                onThemeChange = { newMode ->
                                    themeRepo.themeMode = newMode
                                    themeMode = newMode
                                },
                                onAccentChange = { newAccent ->
                                    themeRepo.accentColor = newAccent
                                    accentColor = newAccent
                                },
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToWorkshop = { navController.navigate("workshop") }
                            )
                        }
                        composable(
                            "workshop",
                            enterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeIn(animationSpec = springSpec)
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) + fadeOut(animationSpec = springSpec)
                            }
                        ) {
                            WorkshopScreen(
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
