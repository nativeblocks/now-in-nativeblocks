package io.nativeblocks.nativeblocks.popcorn

import android.content.Context
import android.util.Log
import io.nativeblocks.core.api.NativeblocksEdition
import io.nativeblocks.core.api.NativeblocksManager
import io.nativeblocks.core.api.provider.logger.INativeLogger
import io.nativeblocks.core.api.provider.logger.LoggerEventLevel
import io.nativeblocks.foundation.FoundationProvider
import io.nativeblocks.wandkit.DevKit

fun initNativeblocks(context: Context) {
    NativeblocksManager.initialize(
        applicationContext = context,
        edition = NativeblocksEdition.Cloud(
            endpoint = BuildConfig.NATIVEBLOCKS_API_URL,
            apiKey = BuildConfig.NATIVEBLOCKS_API_KEY,
            developmentMode = BuildConfig.DEBUG
        )
    )
    FoundationProvider.provide()

    if (BuildConfig.DEBUG) {
        val devKit = DevKit.Builder()
            .keepScreenOn()
            .autoConnect()
            .enableLogging()
            .build()
        NativeblocksManager.getInstance().wandKit(devKit)
    }

    NativeblocksManager.getInstance().provideEventLogger("APP_LOGGER", AppLogger())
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