package io.nativeblocks.nativeblocks.popcorn

import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import io.nativeblocks.core.api.NativeblocksEdition
import io.nativeblocks.core.api.NativeblocksManager
import io.nativeblocks.core.api.provider.logger.INativeLogger
import io.nativeblocks.core.api.provider.logger.LoggerEventLevel
import io.nativeblocks.foundation.FoundationProvider
import io.nativeblocks.nativeblocks.popcorn.action.GetMostPopularTitlesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetRecentReleasesAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTitleDetailsAction
import io.nativeblocks.nativeblocks.popcorn.action.GetTopRatedTitlesAction
import io.nativeblocks.nativeblocks.popcorn.action.GoBackAction
import io.nativeblocks.nativeblocks.popcorn.action.NavigateToDetailAction
import io.nativeblocks.nativeblocks.popcorn.action.ParseTitleDetailAction
import io.nativeblocks.nativeblocks.popcorn.integration.consumer.action.AppActionProvider
import io.nativeblocks.nativeblocks.popcorn.integration.consumer.block.AppBlockProvider
import io.nativeblocks.wandkit.DevKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class Nativeblocks(
    private val context: Context,
    private val getRecentReleasesAction: GetRecentReleasesAction,
    private val getTitleDetailsAction: GetTitleDetailsAction,
    private val getTopRatedTitlesAction: GetTopRatedTitlesAction,
    private val getMostPopularTitlesAction: GetMostPopularTitlesAction,
    private val goBackAction: GoBackAction,
    private val navigateToDetailAction: NavigateToDetailAction,
    private val parseTitleDetailAction: ParseTitleDetailAction
) {
    fun initNativeblocks() {
        NativeblocksManager.initialize(
            applicationContext = context,
            edition = NativeblocksEdition.Cloud(
                endpoint = BuildConfig.NATIVEBLOCKS_API_URL,
                apiKey = BuildConfig.NATIVEBLOCKS_API_KEY,
                developmentMode = BuildConfig.DEBUG
            )
        )
        FoundationProvider.provide()
        AppBlockProvider.provideBlocks()
        AppActionProvider.provideActions(
            getRecentReleasesAction = getRecentReleasesAction,
            getTitleDetailsAction = getTitleDetailsAction,
            getTopRatedTitlesAction = getTopRatedTitlesAction,
            getMostPopularTitlesAction = getMostPopularTitlesAction,
            goBackAction = goBackAction,
            navigateToDetailAction = navigateToDetailAction,
            parseTitleDetailAction = parseTitleDetailAction,
        )
        NativeblocksManager.getInstance().provideEventLogger("APP_LOGGER", AppLogger())
    }
    suspend fun initWandkit(activity: ComponentActivity) {
        withContext(Dispatchers.IO) {
            if (BuildConfig.DEBUG) {
                val devKit = DevKit.Builder(activity)
                    .keepScreenOn()
                    .autoConnect()
                    .logTracking()
                    .build()
                NativeblocksManager.getInstance().wandkit(devKit)
            }
        }
    }
}

private class AppLogger : INativeLogger {
    override fun log(
        level: LoggerEventLevel,
        event: String,
        message: String,
        parameters: Map<String, String>
    ) {
        val jsonBuilder = StringBuilder()
        jsonBuilder.appendLine("{")
        jsonBuilder.appendLine("  \"level\": \"${level.name}\",")
        jsonBuilder.appendLine("  \"event\": \"${event}\",")
        jsonBuilder.appendLine("  \"message\": \"${message.replace("\"", "\\\"")}\",")
        jsonBuilder.appendLine("  \"parameters\": {")
        val entries = parameters.entries.toList()
        for (i in entries.indices) {
            val entry = entries[i]
            val comma = if (i != entries.size - 1) "," else ""
            jsonBuilder.appendLine("    \"${entry.key}\": \"${entry.value.replace("\"", "\\\"")}\"$comma")
        }
        jsonBuilder.appendLine("  }")
        jsonBuilder.appendLine("}")

        val logTag = "NativeblocksLogger"
        val logMsg = jsonBuilder.toString()
        when (level) {
            LoggerEventLevel.INFO -> Log.i(logTag, logMsg)
            LoggerEventLevel.DEBUG -> Log.d(logTag, logMsg)
            LoggerEventLevel.ERROR -> Log.e(logTag, logMsg)
            LoggerEventLevel.WARNING -> Log.w(logTag, logMsg)
        }
    }
}