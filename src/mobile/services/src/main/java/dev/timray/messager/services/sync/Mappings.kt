package dev.timray.messager.services.sync

import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalOutboxItemDto
import dev.timray.messager.services.remote.data.dtos.SyncCommandDto

internal fun LocalOutboxItemDto.toSyncCommand(): SyncCommandDto {
    val path =
        when (type) {
            SyncEntityType.USER_PROFILE if operation == SyncOperation.CREATED -> {
                "/accounts/profiles/data:create"
            }

            SyncEntityType.USER_PROFILE if operation == SyncOperation.UPDATED -> {
                "/accounts/profiles/data:update"
            }

            SyncEntityType.CONTACT if operation == SyncOperation.CREATED -> {
                "/address-book/contact:add-or-update"
            }

            SyncEntityType.CHAT if operation == SyncOperation.CREATED -> {
                "/conversation:create"
            }

            SyncEntityType.MESSAGE if (
                operation == SyncOperation.CREATED ||
                    operation == SyncOperation.UPDATED
            ) -> {
                "/conversations/message:send"
            }

            else -> {
                error("The requested entity type and operation are not supported.")
            }
        }

    return SyncCommandDto(
        path = path,
        json = json,
    )
}
