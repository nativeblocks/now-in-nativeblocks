package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

@OptIn(ExperimentalLayoutApi::class)
@NativeBlock(
    keyType = "POPCORN_GENRE_CHIPS",
    name = "Genre Chips",
    description = "Displays genre tags as chips in a flow layout",
    version = 1,
    versionName = "1"
)
@Composable
fun GenreChips(
    @NativeBlockData(description = "JSON array of genre strings, e.g., [\"Action\", \"Drama\"]")
    genresJson: String = "[]",
    @NativeBlockProp(
        description = "Chip style",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("filled", "Filled"),
            NativeBlockValuePickerOption("outlined", "Outlined")
        ],
        defaultValue = "outlined"
    )
    chipStyle: String = "outlined",
    @NativeBlockProp(
        description = "Font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    fontSize: TextUnit = 12.sp,
    @NativeBlockProp(
        description = "Text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    textColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Background color for filled chips (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#111827"
    )
    backgroundColor: String = "#111827",
    @NativeBlockProp(
        description = "Border color for outlined chips (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    borderColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Border opacity (0.0 to 1.0)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "0.3"
    )
    borderOpacity: String = "0.3",
    @NativeBlockProp(
        description = "Corner radius in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Shape"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "16"
    )
    cornerRadius: Dp = 16.dp,
    @NativeBlockProp(
        description = "Horizontal padding inside chip in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    chipHorizontalPadding: Dp = 12.dp,
    @NativeBlockProp(
        description = "Vertical padding inside chip in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "6"
    )
    chipVerticalPadding: Dp = 6.dp,
    @NativeBlockProp(
        description = "Spacing between chips in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    chipSpacing: Dp = 8.dp,
    @NativeBlockProp(
        description = "Container horizontal padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "16"
    )
    containerHorizontalPadding: Dp = 16.dp,
    @NativeBlockProp(
        description = "Container vertical padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    containerVerticalPadding: Dp = 8.dp
) {

    val genres = remember(genresJson) {
        genresJson
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    val parsedBorderOpacity = borderOpacity.toFloatOrNull() ?: 0.3f
    val txtColor = parseGenreColor(textColor)
    val bgColor = parseGenreColor(backgroundColor)
    val brdColor = parseGenreColor(borderColor).copy(alpha = parsedBorderOpacity.coerceIn(0f, 1f))
    val isFilled = chipStyle.lowercase() == "filled"

    FlowRow(
        modifier = Modifier.padding(
            horizontal = containerHorizontalPadding,
            vertical = containerVerticalPadding
        ),
        horizontalArrangement = Arrangement.spacedBy(chipSpacing),
        verticalArrangement = Arrangement.spacedBy(chipSpacing)
    ) {
        genres.forEach { genre ->
            GenreChip(
                text = genre,
                textColor = txtColor,
                backgroundColor = if (isFilled) bgColor else Color.Transparent,
                borderColor = brdColor,
                showBorder = !isFilled,
                cornerRadius = cornerRadius,
                horizontalPadding = chipHorizontalPadding,
                verticalPadding = chipVerticalPadding,
                fontSize = fontSize
            )
        }
    }
}

@Composable
private fun GenreChip(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    showBorder: Boolean,
    cornerRadius: Dp,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    fontSize: TextUnit
) {
    val shape = RoundedCornerShape(cornerRadius)

    Text(
        text = text,
        color = textColor,
        fontSize = fontSize,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(shape)
            .then(
                if (showBorder) {
                    Modifier.border(width = 1.dp, color = borderColor, shape = shape)
                } else {
                    Modifier
                }
            )
            .background(backgroundColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    )
}

private fun parseGenreColor(hex: String): Color {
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
