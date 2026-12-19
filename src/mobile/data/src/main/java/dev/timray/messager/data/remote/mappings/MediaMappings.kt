package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.remote.contracts.media.ImageResponse
import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

fun ImageResponse.toDTO() =
    ImageResponseDto(
        id = id,
        url = url,
        altText = altText,
        description = description,
    )
