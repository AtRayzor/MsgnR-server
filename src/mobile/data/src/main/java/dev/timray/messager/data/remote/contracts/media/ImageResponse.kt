package dev.timray.messager.data.remote.contracts.media

import kotlinx.serialization.Serializable

@Serializable
data class ImageResponse(
    val id: String,
    val url: String,
    val altText: String,
    val description: String,
)
