package io.nativeblocks.nativeblocks.popcorn.block

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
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
import io.nativeblocks.compiler.type.NativeBlockProp
import io.nativeblocks.compiler.type.NativeBlockValuePicker
import io.nativeblocks.compiler.type.NativeBlockValuePickerOption
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition
import io.nativeblocks.foundation.util.isHttpUrl
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class PersonItem(
    val id: String? = null,
    val name: String? = null,
    val displayName: String? = null,
    val image: PersonImage? = null,
    val primaryImage: PersonImage? = null,
    val characters: List<String> = emptyList()
) {
    val effectiveName: String?
        get() = displayName ?: name

    val effectiveImage: PersonImage?
        get() = primaryImage ?: image
}

@Serializable
private data class PersonImage(
    val url: String? = null
)

@NativeBlock(
    keyType = "POPCORN_PERSON_LIST",
    name = "Person List",
    description = "Horizontal scrollable list of people (directors, writers, cast)",
    version = 1,
    versionName = "1"
)
@Composable
fun PersonList(
    @NativeBlockData(description = "Section title (e.g., 'Directors', 'Cast')")
    sectionTitle: String = "",
    @NativeBlockData(description = "JSON array of person objects")
    personsJson: String = "[]",
    @NativeBlockProp(
        description = "Image style",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("circle", "Circle"),
            NativeBlockValuePickerOption("rounded", "Rounded")
        ],
        defaultValue = "circle"
    )
    imageStyle: String = "circle",
    @NativeBlockProp(
        description = "Show character names (for cast)",
        valuePickerGroup = NativeBlockValuePickerPosition("Style"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "false"
    )
    showCharacters: Boolean = false,
    @NativeBlockProp(
        description = "Image size in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Size"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "64"
    )
    imageSize: Dp = 64.dp,
    @NativeBlockProp(
        description = "Item width in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Size"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "80"
    )
    itemWidth: Dp = 80.dp,
    @NativeBlockProp(
        description = "Title font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "16"
    )
    titleFontSize: TextUnit = 16.sp,
    @NativeBlockProp(
        description = "Name font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    nameFontSize: TextUnit = 12.sp,
    @NativeBlockProp(
        description = "Character font size in SP",
        valuePickerGroup = NativeBlockValuePickerPosition("Typography"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "10"
    )
    characterFontSize: TextUnit = 10.sp,
    @NativeBlockProp(
        description = "Title color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    titleColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Name color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    nameColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Character color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#FFFFFF"
    )
    characterColor: String = "#FFFFFF",
    @NativeBlockProp(
        description = "Character text opacity (0.0 to 1.0)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        defaultValue = "0.6"
    )
    characterOpacity: String = "0.6",
    @NativeBlockProp(
        description = "Placeholder background color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#111827"
    )
    placeholderColor: String = "#111827",
    @NativeBlockProp(
        description = "Item spacing in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Spacing"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "12"
    )
    itemSpacing: Dp = 12.dp,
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
    val persons = remember(personsJson) {
        try {
            json.decodeFromString<List<PersonItem>>(personsJson)
        } catch (e: Exception) {
            emptyList()
        }
    }

    if (persons.isEmpty()) return

    val parsedCharacterOpacity = characterOpacity.toFloatOrNull() ?: 0.6f
    val titleCol = parsePersonColor(titleColor)
    val nameCol = parsePersonColor(nameColor)
    val charCol = parsePersonColor(characterColor).copy(alpha = parsedCharacterOpacity.coerceIn(0f, 1f))
    val placeholderCol = parsePersonColor(placeholderColor)
    val isCircle = imageStyle.lowercase() == "circle"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = verticalPadding)
    ) {
        if (sectionTitle.isNotBlank()) {
            Text(
                text = sectionTitle,
                color = titleCol,
                fontSize = titleFontSize,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            items(persons) { person ->
                PersonCard(
                    person = person,
                    imageSize = imageSize,
                    itemWidth = itemWidth,
                    isCircle = isCircle,
                    showCharacters = showCharacters,
                    nameColor = nameCol,
                    characterColor = charCol,
                    placeholderColor = placeholderCol,
                    nameFontSize = nameFontSize,
                    characterFontSize = characterFontSize
                )
            }
        }
    }
}

@Composable
private fun PersonCard(
    person: PersonItem,
    imageSize: Dp,
    itemWidth: Dp,
    isCircle: Boolean,
    showCharacters: Boolean,
    nameColor: Color,
    characterColor: Color,
    placeholderColor: Color,
    nameFontSize: TextUnit,
    characterFontSize: TextUnit
) {
    val imageUrl = person.effectiveImage?.url
    val personName = person.effectiveName
    val shape = if (isCircle) CircleShape else RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier.width(itemWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(imageSize)
                .clip(shape)
                .background(placeholderColor),
            contentAlignment = Alignment.Center
        ) {
            if (imageUrl != null && imageUrl.isHttpUrl()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl.trim())
                        .scale(Scale.FILL)
                        .bitmapConfig(Bitmap.Config.RGB_565)
                        .crossfade(true)
                        .build(),
                    contentDescription = personName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(imageSize)
                        .clip(shape)
                )
            } else {
                // Show initials as placeholder
                val initials = personName?.split(" ")
                    ?.mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    ?.take(2)
                    ?.joinToString("") ?: "?"
                Text(
                    text = initials,
                    color = nameColor.copy(alpha = 0.5f),
                    fontSize = (imageSize.value / 3).sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = personName ?: "Unknown",
            color = nameColor,
            fontSize = nameFontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        if (showCharacters && person.characters.isNotEmpty()) {
            Text(
                text = person.characters.first(),
                color = characterColor,
                fontSize = characterFontSize,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun parsePersonColor(hex: String): Color {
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
