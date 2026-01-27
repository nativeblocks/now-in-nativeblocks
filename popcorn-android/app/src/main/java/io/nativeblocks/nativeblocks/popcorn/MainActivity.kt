package io.nativeblocks.nativeblocks.popcorn

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.nativeblocks.core.api.NativeblocksError
import io.nativeblocks.core.api.NativeblocksFrame
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationEvent
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationManager
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

private sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    data object Settings : BottomNavItem("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    private val nativeblocks: Nativeblocks by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemGestures())
            view.updatePadding(bottom = insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                var isInitialized by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    val isDevMode = nativeblocks.getDevMode()
                    nativeblocks.initNativeblocks(developmentMode = isDevMode)
                    if (isDevMode) {
                        nativeblocks.initDevKit(this@MainActivity)
                    } else {
                        nativeblocks.initPreviewKit()
                    }
                    isInitialized = true
                }

                if (isInitialized) {
                    AppNavigation(
                        nativeblocks = nativeblocks,
                        activity = this@MainActivity
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF111827)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppNavigation(nativeblocks: Nativeblocks, activity: ComponentActivity) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(BottomNavItem.Home, BottomNavItem.Settings)
    val showBottomBar = currentRoute in listOf("home", "settings")

    LaunchedEffect(Unit) {
        NavigationManager.navigationEvents.collect { event ->
            when (event) {
                is NavigationEvent.NavigateToDetail -> {
                    navController.navigate("detail/${event.titleId}")
                }
                is NavigationEvent.GoBack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111827)),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = Color(0XFF111827),
                    contentColor = Color.White
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = Color.White,
                                unselectedIconColor = Color(0xFF9CA3AF),
                                unselectedTextColor = Color(0xFF9CA3AF),
                                indicatorColor = Color(0xFF374151)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                NativeblocksFrame(
                    route = "/home",
                    routeArguments = emptyMap(),
                    loading = @Composable {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF111827)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    },
                    error = @Composable { message ->
                        NativeblocksError(message)
                        Log.e("NativeblocksFrame", message)
                    }
                )
            }
            composable("settings") {
                SettingsScreen(nativeblocks = nativeblocks, activity = activity)
            }
            composable("detail/{id}") { backStackEntry ->
                val titleId = backStackEntry.arguments?.getString("id") ?: ""
                NativeblocksFrame(
                    route = "/detail/{id}",
                    routeArguments = mapOf("id" to titleId),
                    loading = @Composable {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF111827)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color.White)
                        }
                    },
                    error = @Composable { message ->
                        NativeblocksError(message)
                        Log.e("NativeblocksFrame", message)
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsScreen(nativeblocks: Nativeblocks, activity: ComponentActivity) {
    var isDevMode by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isDevMode = nativeblocks.getDevMode()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF374151))
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 24.dp, top = 48.dp)
        )

        Text(
            text = "SDK Information",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        SettingsRow(
            label = "Nativeblocks Core SDK",
            value = "1.8.0"
        )

        SettingsRow(
            label = "Nativeblocks Compiler",
            value = "1.3.2"
        )

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 16.dp),
            color = Color(0xFF4B5563)
        )

        Text(
            text = "Configuration",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Development Mode",
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = if (isDevMode) "Currently in Dev mode" else "Currently in Prod mode",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Switch(
                checked = isDevMode,
                onCheckedChange = { newValue ->
                    isDevMode = newValue
                    scope.launch {
                        nativeblocks.saveDevMode(newValue)
                        nativeblocks.reinitialize(developmentMode = newValue)
                        if (newValue) {
                            nativeblocks.initDevKit(activity)
                        } else {
                            nativeblocks.initPreviewKit()
                        }
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFFBBF24),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFF6B7280)
                )
            )
        }
    }
}

@Composable
private fun SettingsRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 16.sp,
            color = Color.White
        )
        Text(
            text = value,
            fontSize = 16.sp,
            color = Color(0xFFFBBF24),
            fontWeight = FontWeight.Medium
        )
    }
}
