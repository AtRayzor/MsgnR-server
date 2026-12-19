package dev.timray.messager.data.local.mappings

import dev.timray.messager.data.local.db.ContactsSearchQuery
import dev.timray.messager.data.local.db.QueryContactsByUser
import dev.timray.messager.data.local.db.RelatedUser
import dev.timray.messager.data.local.db.SyncOutbox
import dev.timray.messager.data.remote.contracts.contacts.AddContactCommand
import dev.timray.messager.data.remote.contracts.contacts.AddContactCommandPayload
import dev.timray.messager.services.data.serialization.messageRJson
import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.utils.toUrlSafeBase64
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

fun QueryContactsByUser.toDTO(): LocalContactQueryDto =
    LocalContactQueryDto(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto =
            if (id_ != null) {
                LocalImageQueryDto(
                    id = id_,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            } else {
                null
            },
        groupChatIds = emptyList(),
        pairChatId = conversationId_,
        fallbackColor = fallbackColor,
    )

fun ContactsSearchQuery.toDTO(): LocalContactQueryDto =
    LocalContactQueryDto(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto =
            if (id_ != null) {
                LocalImageQueryDto(
                    id = id_,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            } else {
                null
            },
        groupChatIds = emptyList(),
        pairChatId = conversationId_,
        fallbackColor = fallbackColor,
    )

@OptIn(ExperimentalUuidApi::class)
fun LocalCreateContactDto.toEntity(userId: String) =
    RelatedUser(
        id = Uuid.generateV7().toUrlSafeBase64(),
        resourceId = resourceId,
        userId = userId,
        accountResourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        editeAt = null,
        createdAt = Clock.System.now().toEpochMilliseconds(),
        updatedAt = null,
        deletedAt = null,
        isContact = true,
        fallbackColor = fallbackColor,
    )

fun RelatedUser.toSyncItem(): SyncOutbox =
    SyncOutbox(
        id = 0,
        entityType = SyncEntityType.CONTACT,
        operation = SyncOperation.CREATED,
        payload = messageRJson.encodeToString(mapToRemoteCreateCommand()),
        changedAt = createdAt,
        syncedAt = null,
        retry = 0,
    )

private fun RelatedUser.mapToRemoteCreateCommand(): AddContactCommand =
    AddContactCommand(
        payload =
            AddContactCommandPayload(
                targetId = resourceId,
            ),
    )
