package dev.timray.messager.data.local.mappings

import dev.timray.messager.data.local.db.SyncMetadata
import dev.timray.messager.services.local.data.SyncEntityType

fun syncMetadata(entityType: SyncEntityType): SyncMetadata =
    SyncMetadata(
        id = 0,
        entityType = entityType,
        lastRemoteSync = null,
        lastOutgoingSync = null,
    )
