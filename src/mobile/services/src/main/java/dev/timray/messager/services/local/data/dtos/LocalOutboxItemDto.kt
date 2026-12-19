package dev.timray.messager.services.local.data.dtos

import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType

data class LocalOutboxItemDto(
    val id: Long,
    val type: SyncEntityType,
    val operation: SyncOperation,
    val json: String,
    val createdAt: Long,
)

data class LocalCreateOutboxItemDto(
    val type: SyncEntityType,
    val operation: SyncOperation,
    val json: String,
    val createdAt: Long,
)
