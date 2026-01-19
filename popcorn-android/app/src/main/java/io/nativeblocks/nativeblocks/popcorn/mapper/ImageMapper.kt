package io.nativeblocks.nativeblocks.popcorn.mapper

import io.nativeblocks.nativeblocks.popcorn.network.Image
import io.nativeblocks.nativeblocks.popcorn.network.Title
import io.nativeblocks.nativeblocks.popcorn.network.TitleDetail

private const val PLACEHOLDER_IMAGE_URL = "https://placehold.net/6-600x800.png"

fun Image?.toSafeUrl(): String {
    return this?.url?.takeIf { it.isNotBlank() } ?: PLACEHOLDER_IMAGE_URL
}

fun Title.withSafeImage(): Title {
    return copy(
        primaryImage = Image(
            url = primaryImage.toSafeUrl(),
            width = primaryImage?.width,
            height = primaryImage?.height,
            caption = primaryImage?.caption
        )
    )
}

fun TitleDetail.withSafeImage(): TitleDetail {
    return copy(
        primaryImage = Image(
            url = primaryImage.toSafeUrl(),
            width = primaryImage?.width,
            height = primaryImage?.height,
            caption = primaryImage?.caption
        )
    )
}

fun List<Title>.withSafeImages(): List<Title> {
    return map { it.withSafeImage() }
}
