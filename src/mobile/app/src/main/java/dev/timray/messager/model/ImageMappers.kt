package dev.timray.messager.model

import dev.timray.messager.core.PhotoInfo
import dev.timray.messager.data.remote.contracts.media.ImageResponse
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.services.remote.data.dtos.media.ImageResponseDto

fun LocalImageQueryDto.toPhotoInfo(): PhotoInfo =
    PhotoInfo(
        src = url,
        altText = altText,
    )

fun ImageResponseDto.toPhotoInfo(): PhotoInfo =
    PhotoInfo(
        src = url,
        altText = altText,
    )
