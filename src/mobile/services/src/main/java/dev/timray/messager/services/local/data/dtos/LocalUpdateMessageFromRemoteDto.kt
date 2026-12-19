package dev.timray.messager.services.local.data.dtos

data class LocalUpdateMessageFromRemoteDto(
    val remoteId: String,
    val editedAt: Long,
    val text: String,
)
