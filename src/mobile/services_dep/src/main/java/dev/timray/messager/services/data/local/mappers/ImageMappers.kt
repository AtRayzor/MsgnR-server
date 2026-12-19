package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.services.data.local.db.QueryImages
import dev.timray.messager.services.data.local.dtos.LocalImageQueryDto

fun QueryImages.toDTO() =
    LocalImageQueryDto(
        id = id,
        url = url,
        altText = altText,
        description = description,
    )
