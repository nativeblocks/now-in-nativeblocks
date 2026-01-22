package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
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
    keyType = "POPCORN_YEAR_BADGE",
    name = "Year Badge",
    description = "Displays release year, optionally with end year for series",
    version = 1,
    versionName = "1"
)
@Composable
fun YearBadge(
    @NativeBlockData(description = "Start year (release year)")
    startYear: String = "",
    @NativeBlockData(description = "End year (for TV series, optional)")
    endYear: String = "",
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
        description = "Show calendar icon",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "false"
    )
    showIcon: Boolean = false,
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
    val start = startYear.toIntOrNull()
    val end = endYear.toIntOrNull()

    if (start == null) return

    val yearText = when {
        end != null && end != start -> "$start–$end"
        end != null && end == start -> start.toString()
        else -> start.toString()
    }

    val txtColor = parseYearColor(textColor)
    val bgColor = parseYearColor(backgroundColor)
    val isBadge = displayStyle.lowercase() == "badge"

    val content = @Composable {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showIcon) {
                Text(
                    text = "📅 ",
                    fontSize = fontSize
                )
            }
            Text(
                text = yearText,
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

private fun parseYearColor(hex: String): Color {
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
