package dev.timray.messager.services.data.remote.contracts.media

import kotlinx.serialization.Serializable

@Serializable
data class UploadImageResponse(
    val url: String,
)
