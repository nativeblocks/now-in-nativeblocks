package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.nativeblocks.compiler.type.BlockIndex
import io.nativeblocks.compiler.type.NativeBlock
import io.nativeblocks.compiler.type.NativeBlockData
import io.nativeblocks.compiler.type.NativeBlockProp
import io.nativeblocks.compiler.type.NativeBlockSlot
import io.nativeblocks.compiler.type.NativeBlockValuePicker
import io.nativeblocks.compiler.type.NativeBlockValuePickerOption
import io.nativeblocks.compiler.type.NativeBlockValuePickerPosition
import io.nativeblocks.nativeblocks.popcorn.network.Title
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.math.absoluteValue

@NativeBlock(
    name = "Carousel Container",
    keyType = "POPCORN_CAROUSEL_CONTAINER",
    description = "A banner-style carousel with full-width items and peek effect for movie banners.",
    version = 3,
    versionName = "3"
)
@Composable
fun CarouselContainerBlock(
    @NativeBlockData(
        description = "JSON array of items to display. Each item in the array will render one card slot."
    )
    itemsJson: String = "[]",

    @NativeBlockProp(
        description = "Horizontal padding on start/end of carousel in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "16"
    )
    horizontalPadding: Int = 16,

    @NativeBlockProp(
        description = "Amount of next/previous item visible in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "32"
    )
    peekAmount: Int = 32,

    @NativeBlockProp(
        description = "Spacing between items in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "12"
    )
    itemSpacing: Int = 12,

    @NativeBlockProp(
        description = "Scale effect for non-focused items (0.0 to 1.0)",
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Animation"),
        defaultValue = "0.92"
    )
    unfocusedScale: String = "0.92",

    @NativeBlockProp(
        description = "Alpha effect for non-focused items (0.0 to 1.0)",
        valuePicker = NativeBlockValuePicker.TEXT_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Animation"),
        defaultValue = "0.6"
    )
    unfocusedAlpha: String = "0.6",

    @NativeBlockProp(
        description = "Enable scale animation on scroll",
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("true", "Enabled"),
            NativeBlockValuePickerOption("false", "Disabled")
        ],
        valuePickerGroup = NativeBlockValuePickerPosition("Animation"),
        defaultValue = "true"
    )
    enableScaleAnimation: String = "true",

    @NativeBlockSlot(description = "Slot for each card item. The index is passed to identify which item to render.")
    onItem: @Composable (index: BlockIndex) -> Unit
) {
    val items: List<Title> = remember(itemsJson) {
        try {
            Json.decodeFromJsonElement<List<Title>>(Json.parseToJsonElement(itemsJson))
        } catch (e: Exception) {
            emptyList()
        }
    }

    if (items.isEmpty()) return

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { items.size }
    )

    val scaleEnabled = enableScaleAnimation == "true"
    val parsedUnfocusedScale = unfocusedScale.toFloatOrNull() ?: 0.92f
    val parsedUnfocusedAlpha = unfocusedAlpha.toFloatOrNull() ?: 0.6f

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val totalSidePadding = horizontalPadding + peekAmount
    val pageWidth = screenWidth - (totalSidePadding * 2)

    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = totalSidePadding.dp),
        pageSize = PageSize.Fixed(pageWidth.dp),
        pageSpacing = itemSpacing.dp,
        verticalAlignment = Alignment.CenterVertically
    ) { page ->
        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue

        val scale by animateFloatAsState(
            targetValue = if (scaleEnabled) {
                lerp(
                    start = parsedUnfocusedScale,
                    stop = 1f,
                    fraction = 1f - pageOffset.coerceIn(0f, 1f)
                )
            } else 1f,
            label = "scaleAnimation"
        )

        val alpha by animateFloatAsState(
            targetValue = if (scaleEnabled) {
                lerp(
                    start = parsedUnfocusedAlpha,
                    stop = 1f,
                    fraction = 1f - pageOffset.coerceIn(0f, 1f)
                )
            } else 1f,
            label = "alphaAnimation"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                },
            contentAlignment = Alignment.Center
        ) {
            onItem(page)
        }
    }
}
