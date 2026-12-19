package dev.timray.messager.screens.chats.model

import dev.timray.messager.BuildConfig
import dev.timray.messager.core.PhotoInfo

fun PhotoInfo.Companion.create(
    route: String,
    altText: String,
) = PhotoInfo(
    src = "${BuildConfig.IMAGE_URL}/$route",
    altText = altText,
)
