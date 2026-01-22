package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class LanguageItem(
    val code: String? = null,
    val name: String? = null
)

@OptIn(ExperimentalLayoutApi::class)
@NativeBlock(
    keyType = "POPCORN_LANGUAGE_LIST",
    name = "Language List",
    description = "Displays language names from spoken languages array",
    version = 1,
    versionName = "1"
)
@Composable
fun LanguageList(
    @NativeBlockData(description = "JSON array of language objects with code and name")
    languagesJson: String = "[]",
    @NativeBlockProp(
        description = "Display format",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("chips", "Chips"),
            NativeBlockValuePickerOption("inline", "Inline Text")
        ],
        defaultValue = "inline"
    )
    displayFormat: String = "inline",
    @NativeBlockProp(
        description = "Show language code instead of name",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "false"
    )
    showCode: Boolean = false,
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
        description = "Background color for chips (hex format)",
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
        description = "Chip spacing in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    chipSpacing: Dp = 8.dp,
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
    val json = remember { Json { ignoreUnknownKeys = true } }
    val languages = remember(languagesJson) {
        try {
            json.decodeFromString<List<LanguageItem>>(languagesJson)
        } catch (e: Exception) {
            emptyList()
        }
    }

    if (languages.isEmpty()) return

    val txtColor = parseLanguageColor(textColor)
    val bgColor = parseLanguageColor(backgroundColor)
    val isChips = displayFormat.lowercase() == "chips"

    if (isChips) {
        FlowRow(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            horizontalArrangement = Arrangement.spacedBy(chipSpacing),
            verticalArrangement = Arrangement.spacedBy(chipSpacing)
        ) {
            languages.forEach { language ->
                val displayText = if (showCode) language.code else language.name
                if (!displayText.isNullOrBlank()) {
                    Text(
                        text = displayText,
                        color = txtColor,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(cornerRadius))
                            .background(bgColor)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    } else {
        val languageNames = languages.mapNotNull {
            if (showCode) it.code else it.name
        }.filter { it.isNotBlank() }

        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = languageNames.joinToString(", "),
                color = txtColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun parseLanguageColor(hex: String): Color {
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
