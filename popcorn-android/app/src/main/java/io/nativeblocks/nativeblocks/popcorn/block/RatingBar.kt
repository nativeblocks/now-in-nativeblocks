package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
private data class RatingData(
    val aggregateRating: Double? = null,
    val voteCount: Long? = null
)

@NativeBlock(
    keyType = "POPCORN_RATING_BAR",
    name = "Rating Bar",
    description = "Displays movie rating with stars and vote count",
    version = 2,
    versionName = "2"
)
@Composable
fun RatingBar(
    @NativeBlockData(description = "Rating value (0.0 to 10.0) or JSON object with aggregateRating and voteCount")
    rating: String = "0.0",
    @NativeBlockData(description = "Number of votes (ignored if rating is a JSON object)")
    voteCount: String = "0",
    @NativeBlockProp(
        description = "Display style",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("badge", "Badge"),
            NativeBlockValuePickerOption("inline", "Inline"),
            NativeBlockValuePickerOption("detailed", "Detailed")
        ],
        defaultValue = "badge"
    )
    displayStyle: String = "badge",
    @NativeBlockProp(
        description = "Show vote count",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "true"
    )
    showVoteCount: Boolean = true,
    @NativeBlockProp(
        description = "Rating font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "16"
    )
    ratingFontSize: TextUnit = 16.sp,
    @NativeBlockProp(
        description = "Vote count font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    voteCountFontSize: TextUnit = 12.sp,
    @NativeBlockProp(
        description = "Star color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FBBF24"
    )
    starColor: String = "#FBBF24",
    @NativeBlockProp(
        description = "Rating text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    ratingTextColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Vote count text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    voteCountTextColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Vote count opacity (0.0 to 1.0)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "0.6"
    )
    voteCountOpacity: String = "0.6",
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
    val json = remember { Json { ignoreUnknownKeys = true } }

    // Try to parse as JSON object first, then as plain number
    val (ratingValue, votes) = remember(rating, voteCount) {
        try {
            val data = json.decodeFromString<RatingData>(rating)
            Pair(data.aggregateRating ?: 0.0, data.voteCount ?: 0L)
        } catch (e: Exception) {
            // Fallback to plain values
            Pair(rating.toDoubleOrNull() ?: 0.0, voteCount.toLongOrNull() ?: 0L)
        }
    }

    if (ratingValue == 0.0 || votes == 0L) {
        return
    }

    val parsedVoteCountOpacity = voteCountOpacity.toFloatOrNull() ?: 0.6f
    val starCol = parseRatingColor(starColor)
    val ratingCol = parseRatingColor(ratingTextColor)
    val voteCol = parseRatingColor(voteCountTextColor).copy(alpha = parsedVoteCountOpacity.coerceIn(0f, 1f))
    val bgColor = parseRatingColor(backgroundColor)

    when (displayStyle.lowercase()) {
        "badge" -> RatingBadge(
            rating = ratingValue,
            voteCount = votes,
            showVoteCount = showVoteCount,
            starColor = starCol,
            ratingTextColor = ratingCol,
            voteCountTextColor = voteCol,
            backgroundColor = bgColor,
            cornerRadius = cornerRadius,
            horizontalPadding = horizontalPadding,
            verticalPadding = verticalPadding,
            ratingFontSize = ratingFontSize,
            voteCountFontSize = voteCountFontSize
        )
        "inline" -> RatingInline(
            rating = ratingValue,
            voteCount = votes,
            showVoteCount = showVoteCount,
            starColor = starCol,
            ratingTextColor = ratingCol,
            voteCountTextColor = voteCol,
            horizontalPadding = horizontalPadding,
            verticalPadding = verticalPadding,
            ratingFontSize = ratingFontSize,
            voteCountFontSize = voteCountFontSize
        )
        "detailed" -> RatingDetailed(
            rating = ratingValue,
            voteCount = votes,
            starColor = starCol,
            ratingTextColor = ratingCol,
            voteCountTextColor = voteCol,
            backgroundColor = bgColor,
            cornerRadius = cornerRadius,
            horizontalPadding = horizontalPadding,
            verticalPadding = verticalPadding,
            ratingFontSize = ratingFontSize,
            voteCountFontSize = voteCountFontSize
        )
    }
}

@Composable
private fun RatingBadge(
    rating: Double,
    voteCount: Long,
    showVoteCount: Boolean,
    starColor: Color,
    ratingTextColor: Color,
    voteCountTextColor: Color,
    backgroundColor: Color,
    cornerRadius: Dp,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    ratingFontSize: TextUnit,
    voteCountFontSize: TextUnit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "★",
                color = starColor,
                fontSize = ratingFontSize,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = String.format("%.1f", rating),
                color = ratingTextColor,
                fontSize = ratingFontSize,
                fontWeight = FontWeight.Bold
            )
            if (showVoteCount && voteCount > 0) {
                Text(
                    text = "(${formatVoteCount(voteCount)})",
                    color = voteCountTextColor,
                    fontSize = voteCountFontSize,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun RatingInline(
    rating: Double,
    voteCount: Long,
    showVoteCount: Boolean,
    starColor: Color,
    ratingTextColor: Color,
    voteCountTextColor: Color,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    ratingFontSize: TextUnit,
    voteCountFontSize: TextUnit
) {
    Row(
        modifier = Modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "★",
            color = starColor,
            fontSize = ratingFontSize
        )
        Text(
            text = String.format("%.1f", rating),
            color = ratingTextColor,
            fontSize = ratingFontSize,
            fontWeight = FontWeight.SemiBold
        )
        if (showVoteCount && voteCount > 0) {
            Text(
                text = "• ${formatVoteCount(voteCount)} votes",
                color = voteCountTextColor,
                fontSize = voteCountFontSize
            )
        }
    }
}

@Composable
private fun RatingDetailed(
    rating: Double,
    voteCount: Long,
    starColor: Color,
    ratingTextColor: Color,
    voteCountTextColor: Color,
    backgroundColor: Color,
    cornerRadius: Dp,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    ratingFontSize: TextUnit,
    voteCountFontSize: TextUnit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Star rating display (5 stars)
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                val fullStars = (rating / 2).toInt()
                val hasHalfStar = (rating / 2) - fullStars >= 0.5

                repeat(5) { index ->
                    val starChar = when {
                        index < fullStars -> "★"
                        index == fullStars && hasHalfStar -> "★"
                        else -> "☆"
                    }
                    val alpha = when {
                        index < fullStars -> 1f
                        index == fullStars && hasHalfStar -> 0.5f
                        else -> 0.3f
                    }
                    Text(
                        text = starChar,
                        color = starColor.copy(alpha = alpha),
                        fontSize = ratingFontSize
                    )
                }
            }

            Text(
                text = String.format("%.1f/10", rating),
                color = ratingTextColor,
                fontSize = ratingFontSize,
                fontWeight = FontWeight.Bold
            )

            if (voteCount > 0) {
                Text(
                    text = "(${formatVoteCount(voteCount)})",
                    color = voteCountTextColor,
                    fontSize = voteCountFontSize
                )
            }
        }
    }
}

private fun formatVoteCount(count: Long): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}

private fun parseRatingColor(hex: String): Color {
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
