package dev.timray.messager.services.data.remote.contracts.media

import kotlinx.serialization.Serializable

@Serializable
data class UploadImageRequestParams(
    val type: String,
    val id: String?,
    val resourceId: String?,
)

@Serializable
data class UploadImageRequestPayload(
    val fileName: String,
    val altText: String? = null,
    val description: String? = null,
    val data: String,
)

@Serializable
data class UploadImageRequest(
    val params: UploadImageRequestParams,
    val payload: UploadImageRequestPayload,
)
