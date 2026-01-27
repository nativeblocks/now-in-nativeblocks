package io.nativeblocks.nativeblocks.popcorn.block

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import io.nativeblocks.compiler.type.NativeBlock
import io.nativeblocks.compiler.type.NativeBlockData
import io.nativeblocks.compiler.type.NativeBlockEvent
import io.nativeblocks.compiler.type.NativeBlockProp
import io.nativeblocks.compiler.type.NativeBlockValuePicker
import io.nativeblocks.compiler.type.NativeBlockValuePickerOption
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition
import io.nativeblocks.core.api.provider.block.BlockProps
import io.nativeblocks.nativeblocks.popcorn.network.Title
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement

@NativeBlock(
    keyType = "POPCORN_MOVIE_CARD_ITEM",
    name = "Movie Card Item",
    description = "A clickable movie card displaying poster, title, rating, and year with customizable styling",
    version = 4,
    versionName = "4"
)
@Composable
fun MovieCardItem(
    blockProps: BlockProps? = null,
    @NativeBlockData(description = "JSON array of the movie items (Title models)")
    jsonList: String = "[]",
    @NativeBlockData(description = "The movie ID extracted from itemJson - bind this to NavigateToDetailAction's titleId parameter")
    movieId: String = "",
    @NativeBlockProp(
        description = "Card width (e.g., 'match', 'wrap', or number in DP)",
        valuePickerGroup = NativeBlockValuePickerPosition("Size"),
        valuePicker = NativeBlockValuePicker.COMBOBOX_INPUT,
        valuePickerOptions = [
            NativeBlockValuePickerOption("match", "Match parent"),
            NativeBlockValuePickerOption("wrap", "Wrap content"),
        ],
        defaultValue = "150"
    )
    cardWidth: String = "150",
    @NativeBlockProp(
        description = "Image height in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Size"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "220"
    )
    imageHeight: Int = 220,
    @NativeBlockProp(
        description = "Background color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#111827"
    )
    backgroundColor: String = "#111827",
    @NativeBlockProp(
        description = "Title text color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    titleColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Secondary text color for year/genres (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#9CA3AF"
    )
    secondaryTextColor: String = "#9CA3AF",
    @NativeBlockProp(
        description = "Rating star color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FBBF24"
    )
    ratingColor: String = "#FBBF24",
    @NativeBlockProp(
        description = "Title font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "14"
    )
    titleFontSize: TextUnit = 14.sp,
    @NativeBlockProp(
        description = "Secondary text font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    secondaryFontSize: TextUnit = 12.sp,
    @NativeBlockProp(
        description = "Corner radius in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Shape"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    cornerRadius: Dp = 12.dp,
    @NativeBlockProp(
        description = "Content padding in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "8"
    )
    contentPadding: Dp = 8.dp,
    @NativeBlockProp(
        description = "Maximum lines for title",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "2"
    )
    titleMaxLines: Int = 2,
    @NativeBlockProp(
        description = "Show rating badge",
        valuePickerGroup = NativeBlockValuePickerPosition("Display"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("true", "Show"),
            NativeBlockValuePickerOption("false", "Hide")
        ],
        defaultValue = "true"
    )
    showRating: String = "true",
    @NativeBlockProp(
        description = "Show year badge",
        valuePickerGroup = NativeBlockValuePickerPosition("Display"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("true", "Show"),
            NativeBlockValuePickerOption("false", "Hide")
        ],
        defaultValue = "true"
    )
    showYear: String = "true",
    @NativeBlockProp(
        description = "Show genres",
        valuePickerGroup = NativeBlockValuePickerPosition("Display"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("true", "Show"),
            NativeBlockValuePickerOption("false", "Hide")
        ],
        defaultValue = "false"
    )
    showGenres: String = "false",
    @NativeBlockEvent(
        dataBinding = ["movieId"],
        description = "Triggered when the card is clicked. Bind an action to navigate using the parsed movie ID."
    )
    onClick: (id: String) -> Unit = {}
) {

    val list: List<Title>? = remember(jsonList) {
        try {
            Json.decodeFromJsonElement<List<Title>>(Json.parseToJsonElement(jsonList))
        } catch (e: Exception) {
            null
        }
    }

    val item = blockProps?.listItemIndex?.let { list?.get(it) }

    val movieId = movieId.ifBlank { item?.id.orEmpty() }
    val title = item?.primaryTitle ?: item?.originalTitle.orEmpty()
    val imageUrl = item?.primaryImage?.url.orEmpty()
    val rating = item?.rating?.aggregateRating?.let { String.format("%.1f", it) }.orEmpty()
    val year = item?.startYear?.toString().orEmpty()
    val genres = item?.genres?.joinToString(", ").orEmpty()

    val bgColor = parseMovieCardColor(backgroundColor)
    val txtColor = parseMovieCardColor(titleColor)
    val secondaryColor = parseMovieCardColor(secondaryTextColor)
    val starColor = parseMovieCardColor(ratingColor)
    val shape = RoundedCornerShape(cornerRadius)

    val widthModifier = when (cardWidth.lowercase()) {
        "match" -> Modifier.fillMaxWidth()
        "wrap" -> Modifier
        else -> {
            val widthDp = cardWidth.toIntOrNull()?.dp
            if (widthDp != null) Modifier.width(widthDp) else Modifier
        }
    }

    Column(
        modifier = Modifier
            .then(widthModifier)
            .clip(shape)
            .background(bgColor)
            .clickable { onClick(movieId) }
    ) {
        // Movie Poster Image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight.dp)
                .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
        ) {
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl.trim())
                        .scale(Scale.FILL)
                        .bitmapConfig(Bitmap.Config.RGB_565)
                        .crossfade(true)
                        .build(),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight.dp)
                )
            } else {
                // Placeholder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(imageHeight.dp)
                        .background(Color(0xFF1F2937)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title.take(1).uppercase(),
                        color = secondaryColor,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Content Section
        Column(
            modifier = Modifier.padding(contentPadding)
        ) {
            // Title
            Text(
                text = title,
                color = txtColor,
                fontSize = titleFontSize,
                fontWeight = FontWeight.SemiBold,
                maxLines = titleMaxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Rating and Year Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Rating
                if (showRating == "true" && rating.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rating",
                        tint = starColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = rating,
                        color = txtColor,
                        fontSize = secondaryFontSize,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Separator
                if (showRating == "true" && rating.isNotBlank() && showYear == "true" && year.isNotBlank()) {
                    Text(
                        text = " • ",
                        color = secondaryColor,
                        fontSize = secondaryFontSize
                    )
                }

                // Year
                if (showYear == "true" && year.isNotBlank()) {
                    Text(
                        text = year,
                        color = secondaryColor,
                        fontSize = secondaryFontSize
                    )
                }
            }

            // Genres
            if (showGenres == "true" && genres.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = genres,
                    color = secondaryColor,
                    fontSize = secondaryFontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun parseMovieCardColor(hex: String): Color {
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
