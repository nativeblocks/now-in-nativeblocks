package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.nativeblocks.compiler.type.NativeBlock
import io.nativeblocks.compiler.type.NativeBlockData
import io.nativeblocks.compiler.type.NativeBlockProp
import io.nativeblocks.compiler.type.NativeBlockValuePicker
import io.nativeblocks.compiler.type.NativeBlockValuePickerOption
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition

@NativeBlock(
    keyType = "POPCORN_RUNTIME_TEXT",
    name = "Runtime Text",
    description = "Displays movie runtime, accepts seconds or minutes and formats to readable text",
    version = 1,
    versionName = "1"
)
@Composable
fun RuntimeText(
    @NativeBlockData(description = "Runtime value (in seconds or minutes based on inputFormat)")
    runtime: String = "0",
    @NativeBlockProp(
        description = "Input format of the runtime value",
        valuePickerGroup = NativeBlockValuePickerPosition("Format"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("seconds", "Seconds"),
            NativeBlockValuePickerOption("minutes", "Minutes")
        ],
        defaultValue = "seconds"
    )
    inputFormat: String = "seconds",
    @NativeBlockProp(
        description = "Display style",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("badge", "Badge"),
            NativeBlockValuePickerOption("text", "Plain Text")
        ],
        defaultValue = "badge"
    )
    displayStyle: String = "badge",
    @NativeBlockProp(
        description = "Show clock icon",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "true"
    )
    showIcon: Boolean = true,
    @NativeBlockProp(
        description = "Font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "14"
    )
    fontSize: TextUnit = 14.sp,
    @NativeBlockProp(
        description = "Text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    textColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Background color for badge style (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#111827"
    )
    backgroundColor: String = "#111827",
    @NativeBlockProp(
        description = "Corner radius in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Shape"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    cornerRadius: Dp = 8.dp,
    @NativeBlockProp(
        description = "Horizontal padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    horizontalPadding: Dp = 12.dp,
    @NativeBlockProp(
        description = "Vertical padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    verticalPadding: Dp = 8.dp
) {
    val runtimeValue = runtime.toLongOrNull() ?: 0L
    val totalMinutes = when (inputFormat.lowercase()) {
        "seconds" -> runtimeValue / 60
        else -> runtimeValue
    }

    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    val formattedRuntime = when {
        hours > 0 && minutes > 0 -> "${hours}h ${minutes}m"
        hours > 0 -> "${hours}h"
        minutes > 0 -> "${minutes}m"
        else -> "N/A"
    }

    val txtColor = parseRuntimeColor(textColor)
    val bgColor = parseRuntimeColor(backgroundColor)
    val isBadge = displayStyle.lowercase() == "badge"

    val content = @Composable {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showIcon) {
                Text(
                    text = "⏱",
                    color = txtColor,
                    fontSize = fontSize
                )
            }
            Text(
                text = formattedRuntime,
                color = txtColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (isBadge) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(bgColor)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding)
        ) {
            content()
        }
    } else {
        Box(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding)
        ) {
            content()
        }
    }
}

private fun parseRuntimeColor(hex: String): Color {
    return try {
        val colorString = hex.removePrefix("#")
        val colorLong = colorString.toLong(16)
        if (colorString.length == 6) {
            Color(0xFF000000 or colorLong)
        } else {
            Color(colorLong)
        }
    } catch (e: Exception) {
        Color.White
    }
}
