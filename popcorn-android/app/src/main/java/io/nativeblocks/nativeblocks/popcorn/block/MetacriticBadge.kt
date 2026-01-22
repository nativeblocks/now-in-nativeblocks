package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
private data class MetacriticData(
    val score: Int? = null,
    val reviewCount: Int? = null
)

@NativeBlock(
    keyType = "POPCORN_METACRITIC_BADGE",
    name = "Metacritic Badge",
    description = "Displays Metacritic score with color-coded badge",
    version = 1,
    versionName = "1"
)
@Composable
fun MetacriticBadge(
    @NativeBlockData(description = "Metacritic score (0-100) or JSON object with score and reviewCount")
    metacriticData: String = "",
    @NativeBlockProp(
        description = "Show review count",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "false"
    )
    showReviewCount: Boolean = false,
    @NativeBlockProp(
        description = "Use color coding (green/yellow/red based on score)",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "true"
    )
    useColorCoding: Boolean = true,
    @NativeBlockProp(
        description = "Font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "14"
    )
    fontSize: TextUnit = 14.sp,
    @NativeBlockProp(
        description = "Text color (hex format, used when color coding is off)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#000000"
    )
    textColor: String = "#000000",
    @NativeBlockProp(
        description = "Review count text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    reviewCountColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Corner radius in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Shape"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "4"
    )
    cornerRadius: Dp = 4.dp,
    @NativeBlockProp(
        description = "Horizontal padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    horizontalPadding: Dp = 8.dp,
    @NativeBlockProp(
        description = "Vertical padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "4"
    )
    verticalPadding: Dp = 4.dp
) {
    val json = remember { Json { ignoreUnknownKeys = true } }

    // Try to parse as JSON object first, then as plain number
    val (score, reviewCount) = remember(metacriticData) {
        try {
            val data = json.decodeFromString<MetacriticData>(metacriticData)
            Pair(data.score, data.reviewCount)
        } catch (e: Exception) {
            // Try parsing as plain number
            val plainScore = metacriticData.toIntOrNull()
            Pair(plainScore, null)
        }
    }

    if (score == null) return

    // Metacritic color coding
    val badgeColor = if (useColorCoding) {
        when {
            score >= 61 -> Color(0xFF66CC33) // Green - positive
            score >= 40 -> Color(0xFFFFCC33) // Yellow - mixed
            else -> Color(0xFFFF0000) // Red - negative
        }
    } else {
        parseMetacriticColor(textColor)
    }

    val txtColor = if (useColorCoding) {
        if (score >= 40) Color.Black else Color.White
    } else {
        parseMetacriticColor(textColor)
    }

    val reviewTxtColor = parseMetacriticColor(reviewCountColor)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(badgeColor)
                .padding(horizontal = horizontalPadding, vertical = verticalPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = score.toString(),
                color = txtColor,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold
            )
        }

        if (showReviewCount && reviewCount != null && reviewCount > 0) {
            Text(
                text = "$reviewCount reviews",
                color = reviewTxtColor.copy(alpha = 0.7f),
                fontSize = (fontSize.value - 2).sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

private fun parseMetacriticColor(hex: String): Color {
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
