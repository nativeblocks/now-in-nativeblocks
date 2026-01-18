package io.nativeblocks.nativeblocks.popcorn

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import io.nativeblocks.core.api.NativeblocksError
import io.nativeblocks.core.api.NativeblocksFrame
import io.nativeblocks.core.api.NativeblocksLoading

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrameScreen()
        }
    }
}

@Composable
private fun FrameScreen() {
    NativeblocksFrame(
        route = "/welcome",
        routeArguments = mapOf(),
        loading = {
            NativeblocksLoading()
        },
        error = { message ->
            NativeblocksError(message)
            Log.e("NativeblocksFrame", message)
        },
    )
}