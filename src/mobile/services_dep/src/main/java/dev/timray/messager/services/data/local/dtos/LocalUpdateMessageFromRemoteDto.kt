package dev.timray.messager.services.data.local.dtos

data class LocalUpdateMessageFromRemoteDto(
    val remoteId: String,
    val editedAt: Long,
    val text: String,
)
