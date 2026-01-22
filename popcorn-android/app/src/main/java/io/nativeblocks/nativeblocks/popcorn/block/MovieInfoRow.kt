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
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition

@NativeBlock(
    keyType = "POPCORN_MOVIE_INFO_ROW",
    name = "Movie Info Row",
    description = "Displays movie information items in a horizontal row with icons",
    version = 1,
    versionName = "1"
)
@Composable
fun MovieInfoRow(
    @NativeBlockData(description = "Label text for the info item")
    label: String,
    @NativeBlockData(description = "Value text for the info item")
    value: String,
    @NativeBlockProp(
        description = "Font size for label in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    labelFontSize: TextUnit = 12.sp,
    @NativeBlockProp(
        description = "Font size for value in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "14"
    )
    valueFontSize: TextUnit = 14.sp,
    @NativeBlockProp(
        description = "Label text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    labelColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Label text opacity (0.0 to 1.0)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "0.6"
    )
    labelOpacity: String = "0.6",
    @NativeBlockProp(
        description = "Value text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    valueColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Background color (hex format)",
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
    val parsedLabelOpacity = labelOpacity.toFloatOrNull() ?: 0.6f
    val bgColor = parseInfoColor(backgroundColor)
    val labelTextColor = parseInfoColor(labelColor).copy(alpha = parsedLabelOpacity.coerceIn(0f, 1f))
    val valueTextColor = parseInfoColor(valueColor)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(bgColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                color = labelTextColor,
                fontSize = labelFontSize,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = value,
                color = valueTextColor,
                fontSize = valueFontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun parseInfoColor(hex: String): Color {
    return try {
        val colorString = hex.removePrefix("#")
        val colorLong = colorString.toLong(16)
        if (colorString.length == 6) {
            Color(0xFF000000 or colorLong)
        } else {
            Color(colorLong)
        }
    } catch (e: Exception) {
        Color(0xFF111827)
    }
}
