package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    keyType = "POPCORN_TITLE_TEXT",
    name = "Title Text",
    description = "Styled title text for movie titles and headings",
    version = 1,
    versionName = "1"
)
@Composable
fun TitleText(
    @NativeBlockData(description = "The title text to display")
    text: String,
    @NativeBlockProp(
        description = "Font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "24"
    )
    fontSize: TextUnit = 24.sp,
    @NativeBlockProp(
        description = "Font weight",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("normal", "Normal"),
            NativeBlockValuePickerOption("bold", "Bold"),
            NativeBlockValuePickerOption("semibold", "Semi Bold"),
            NativeBlockValuePickerOption("medium", "Medium"),
            NativeBlockValuePickerOption("light", "Light")
        ],
        defaultValue = "bold"
    )
    fontWeight: String = "bold",
    @NativeBlockProp(
        description = "Text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    textColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Text alignment",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("start", "Start"),
            NativeBlockValuePickerOption("center", "Center"),
            NativeBlockValuePickerOption("end", "End")
        ],
        defaultValue = "start"
    )
    alignment: String = "start",
    @NativeBlockProp(
        description = "Maximum number of lines",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "2"
    )
    maxLines: Int = 2,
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
    val color = parseColorSafe(textColor)
    val weight = when (fontWeight.lowercase()) {
        "bold" -> FontWeight.Bold
        "semibold" -> FontWeight.SemiBold
        "medium" -> FontWeight.Medium
        "light" -> FontWeight.Light
        else -> FontWeight.Normal
    }
    val textAlign = when (alignment.lowercase()) {
        "center" -> TextAlign.Center
        "end" -> TextAlign.End
        else -> TextAlign.Start
    }

    Text(
        text = text,
        color = color,
        fontSize = fontSize,
        fontWeight = weight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding)
    )
}

private fun parseColorSafe(hex: String): Color {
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
