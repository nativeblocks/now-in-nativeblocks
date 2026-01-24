package io.nativeblocks.nativeblocks.popcorn

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.nativeblocks.core.api.NativeblocksError
import io.nativeblocks.core.api.NativeblocksFrame
import io.nativeblocks.core.api.NativeblocksLoading
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationEvent
import io.nativeblocks.nativeblocks.popcorn.navigation.NavigationManager
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val nativeblocks: Nativeblocks by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            nativeblocks.initNativeblocks()
            nativeblocks.initWandkit(this@MainActivity)
        }
        ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemGestures())
            view.updatePadding(bottom = insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
        setContent {
            AppNavigation()
        }
    }
}

@Composable
private fun AppNavigation() {
    val navController = rememberNavController()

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
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            NativeblocksFrame(
                route = "/home",
                routeArguments = emptyMap(),
                loading = @Composable { NativeblocksLoading() },
                error = @Composable { message ->
                    NativeblocksError(message)
                    Log.e("NativeblocksFrame", message)
                }
            )
        }
        composable("detail/{id}") { backStackEntry ->
            val titleId = backStackEntry.arguments?.getString("id") ?: ""
            NativeblocksFrame(
                route = "/detail/{id}",
                routeArguments = mapOf("id" to titleId),
                loading = @Composable { NativeblocksLoading() },
                error = @Composable { message ->
                    NativeblocksError(message)
                    Log.e("NativeblocksFrame", message)
                }
            )
        }
    }
}
