package dev.timray.messager.data.remote.dtos.accounts

data class UploadAvatarRequestDto(
    val fileName: String,
    val altText: String,
    val description: String,
    val data: String,
)
