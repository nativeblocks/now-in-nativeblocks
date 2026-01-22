package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    keyType = "POPCORN_DESCRIPTION_TEXT",
    name = "Description Text",
    description = "Body text for movie descriptions and plot summaries",
    version = 1,
    versionName = "1"
)
@Composable
fun DescriptionText(
    @NativeBlockData(description = "The description text to display")
    text: String,
    @NativeBlockProp(
        description = "Font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "14"
    )
    fontSize: TextUnit = 14.sp,
    @NativeBlockProp(
        description = "Line height multiplier",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "1.5"
    )
    lineHeightMultiplier: String = "1.5",
    @NativeBlockProp(
        description = "Text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    textColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Text opacity (0.0 to 1.0)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "0.8"
    )
    textOpacity: String = "0.8",
    @NativeBlockProp(
        description = "Text alignment",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("start", "Start"),
            NativeBlockValuePickerOption("center", "Center"),
            NativeBlockValuePickerOption("end", "End"),
            NativeBlockValuePickerOption("justify", "Justify")
        ],
        defaultValue = "start"
    )
    alignment: String = "start",
    @NativeBlockProp(
        description = "Maximum number of lines (0 for unlimited)",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "0"
    )
    maxLines: Int = 0,
    @NativeBlockProp(
        description = "Horizontal padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "16"
    )
    horizontalPadding: Dp = 16.dp,
    @NativeBlockProp(
        description = "Vertical padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    verticalPadding: Dp = 8.dp
) {
    val parsedOpacity = textOpacity.toFloatOrNull() ?: 0.8f
    val parsedLineHeight = lineHeightMultiplier.toFloatOrNull() ?: 1.5f
    val color = parseDescriptionColor(textColor).copy(alpha = parsedOpacity.coerceIn(0f, 1f))
    val textAlign = when (alignment.lowercase()) {
        "center" -> TextAlign.Center
        "end" -> TextAlign.End
        "justify" -> TextAlign.Justify
        else -> TextAlign.Start
    }
    val lineHeight = (fontSize.value * parsedLineHeight).sp

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        lineHeight = lineHeight,
        textAlign = textAlign,
        maxLines = if (maxLines <= 0) Int.MAX_VALUE else maxLines,
        overflow = if (maxLines > 0) TextOverflow.Ellipsis else TextOverflow.Clip,
        modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding)
    )
}

private fun parseDescriptionColor(hex: String): Color {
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
