package dev.timray.messager.services.local.data.dtos

data class LocalImageQueryDto(
    val id: String,
    val url: String,
    val altText: String,
    val description: String?,
)
