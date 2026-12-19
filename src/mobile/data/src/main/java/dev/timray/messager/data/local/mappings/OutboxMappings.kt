package dev.timray.messager.data.local.mappings

import dev.timray.messager.data.local.db.SyncOutbox
import dev.timray.messager.services.local.data.dtos.LocalCreateOutboxItemDto
import dev.timray.messager.services.local.data.dtos.LocalOutboxItemDto

fun SyncOutbox.toDTO(): LocalOutboxItemDto =
    LocalOutboxItemDto(
        id = id,
        type = entityType,
        operation = operation,
        json = payload,
        createdAt = changedAt,
    )

fun LocalCreateOutboxItemDto.toEntity() =
    SyncOutbox(
        id = 0,
        entityType = type,
        operation = operation,
        payload = json,
        changedAt = createdAt,
        syncedAt = null,
        retry = 0,
    )
