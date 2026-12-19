package dev.timray.messager.data.remote.dtos.media

data class UploadImageRequestDto(
    val type: String,
    val id: String?,
    val resourceId: String?,
    val fileName: String,
    val altText: String? = null,
    val description: String? = null,
    val data: String,
)
