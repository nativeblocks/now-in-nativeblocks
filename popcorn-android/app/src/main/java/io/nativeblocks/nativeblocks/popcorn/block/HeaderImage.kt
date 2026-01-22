package io.nativeblocks.nativeblocks.popcorn.block

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Scale
import io.nativeblocks.compiler.type.NativeBlock
import io.nativeblocks.compiler.type.NativeBlockData
import io.nativeblocks.compiler.type.NativeBlockProp
import io.nativeblocks.compiler.type.NativeBlockValuePicker
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition
import io.nativeblocks.foundation.util.isHttpUrl

@NativeBlock(
    keyType = "POPCORN_HEADER_IMAGE",
    name = "Header Image",
    description = "Full-width header image with optional gradient overlay for movie detail pages",
    version = 1,
    versionName = "1"
)
@Composable
fun HeaderImage(
    @NativeBlockData(description = "The URL of the header image")
    imageUrl: String,
    @NativeBlockProp(
        description = "Height of the header image in DP",
        valuePickerGroup = NativeBlockValuePickerPosition("Size"),
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        defaultValue = "300"
    )
    height: Dp = 300.dp,
    @NativeBlockProp(
        description = "Enable gradient overlay at the bottom",
        valuePickerGroup = NativeBlockValuePickerPosition("Overlay"),
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        defaultValue = "true"
    )
    enableGradient: Boolean = true,
    @NativeBlockProp(
        description = "Background color (hex format)",
        valuePickerGroup = NativeBlockValuePickerPosition("Colors"),
        valuePicker = NativeBlockValuePicker.COLOR_PICKER,
        defaultValue = "#374151"
    )
    backgroundColor: String = "#374151"
) {
    val bgColor = parseColor(backgroundColor)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(bgColor)
    ) {
        if (imageUrl.isHttpUrl()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl.trim())
                    .scale(Scale.FILL)
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .crossfade(true)
                    .build(),
                contentDescription = "Header image",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height)
            )
        }

        if (enableGradient) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height / 2)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                bgColor
                            )
                        )
                    )
            )
        }
    }
}

private fun parseColor(hex: String): Color {
    return try {
        val colorString = hex.removePrefix("#")
        val colorLong = colorString.toLong(16)
        if (colorString.length == 6) {
            Color(0xFF000000 or colorLong)
        } else {
            Color(colorLong)
        }
    } catch (e: Exception) {
        Color(0xFF374151)
    }
}
