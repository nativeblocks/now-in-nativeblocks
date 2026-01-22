package io.nativeblocks.nativeblocks.popcorn.block

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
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

@NativeBlock(
    name = "Lazy Container",
    keyType = "POPCORN_LAZY_CONTAINER",
    description = "A lazy scrolling container that can display items as a row or column.",
    version = 1,
    versionName = "1"
)
@Composable
fun LazyContainerBlock(
    @NativeBlockData(
        description = "JSON array of items to display. Each item in the array will render one card slot."
    )
    itemsJson: String = "[]",

    @NativeBlockProp(
        description = "Layout direction of the container",
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("ROW", "Horizontal (Row)"),
            NativeBlockValuePickerOption("COLUMN", "Vertical (Column)")
        ],
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "COLUMN"
    )
    direction: String = "COLUMN",

    @NativeBlockProp(
        description = "Spacing between items in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "8"
    )
    itemSpacing: Int = 8,

    @NativeBlockProp(
        description = "Content padding start in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Padding"),
        defaultValue = "0"
    )
    paddingStart: Int = 0,

    @NativeBlockProp(
        description = "Content padding end in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Padding"),
        defaultValue = "0"
    )
    paddingEnd: Int = 0,

    @NativeBlockProp(
        description = "Content padding top in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Padding"),
        defaultValue = "0"
    )
    paddingTop: Int = 0,

    @NativeBlockProp(
        description = "Content padding bottom in dp",
        valuePicker = NativeBlockValuePicker.NUMBER_INPUT,
        valuePickerGroup = NativeBlockValuePickerPosition("Padding"),
        defaultValue = "0"
    )
    paddingBottom: Int = 0,

    @NativeBlockProp(
        description = "Cross-axis alignment for items",
        valuePicker = NativeBlockValuePicker.DROPDOWN,
        valuePickerOptions = [
            NativeBlockValuePickerOption("START", "Start"),
            NativeBlockValuePickerOption("CENTER", "Center"),
            NativeBlockValuePickerOption("END", "End")
        ],
        valuePickerGroup = NativeBlockValuePickerPosition("Layout"),
        defaultValue = "START"
    )
    crossAxisAlignment: String = "START",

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

    val contentPadding = PaddingValues(
        start = paddingStart.dp,
        end = paddingEnd.dp,
        top = paddingTop.dp,
        bottom = paddingBottom.dp
    )

    val horizontalAlignment = when (crossAxisAlignment) {
        "START" -> Alignment.Start
        "CENTER" -> Alignment.CenterHorizontally
        "END" -> Alignment.End
        else -> Alignment.Start
    }

    val verticalAlignment = when (crossAxisAlignment) {
        "START" -> Alignment.Top
        "CENTER" -> Alignment.CenterVertically
        "END" -> Alignment.Bottom
        else -> Alignment.Top
    }

    if (direction == "ROW") {
        LazyRow(
            state = rememberLazyListState(),
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(itemSpacing.dp),
            verticalAlignment = verticalAlignment
        ) {
            itemsIndexed(
                items = items,
                key = { _, title -> title.id }
            ) { index, _ ->
                onItem(index)
            }
        }
    } else {
        LazyColumn(
            state = rememberLazyListState(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(itemSpacing.dp),
            horizontalAlignment = horizontalAlignment
        ) {
            itemsIndexed(
                items = items,
                key = { _, title -> title.id }
            ) { index, _ ->
                onItem(index)
            }
        }
    }
}
