package dev.timray.messager.data.local.mappings

import dev.timray.messager.data.local.db.Message
import dev.timray.messager.data.local.db.QueryByConversationId
import dev.timray.messager.data.local.db.QueryImages
import dev.timray.messager.data.local.db.Reaction
import dev.timray.messager.data.local.db.SyncOutbox
import dev.timray.messager.data.remote.contracts.messages.SendMessageRequest
import dev.timray.messager.data.remote.contracts.messages.SendMessageRequestParams
import dev.timray.messager.data.remote.contracts.messages.SendMessageRequestPayload
import dev.timray.messager.services.data.serialization.messageRJson
import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalCreateMessageCommandDto
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.services.local.data.dtos.LocalMessageQueryDto
import dev.timray.messager.services.local.data.dtos.LocalMessageReactionDto
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.toUrlSafeBase64
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
fun LocalCreateMessageCommandDto.toEntity(): Message =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { sentAt ->
            Message(
                id = Uuid.generateV7().toUrlSafeBase64(),
                conversationId = conversationId,
                parentId = parentId,
                text = text,
                senderName = senderName,
                sentAt = sentAt,
                editedAt = null,
                createdAt = sentAt,
                updatedAt = null,
                deletedAt = null,
                lastSyncedWithRemoteAt = null,
                relatedSenderId = if (!sentByUser) senderId else null,
                userSenderId = if (sentByUser) senderId else null,
            )
        }

fun Message.toSyncItem(): SyncOutbox =
    SyncOutbox(
        id = 0,
        entityType = SyncEntityType.MESSAGE,
        operation = SyncOperation.CREATED,
        payload = messageRJson.encodeToString<SendMessageRequest>(mapToRemoteRequest()),
        changedAt = createdAt,
        syncedAt = null,
        retry = 0,
    )

fun QueryByConversationId.toDto(): LocalMessageQueryDto =
    LocalMessageQueryDto(
        id = id,
        conversationId = conversationId,
        text = text,
        senderId = relatedSenderId ?: userSenderId!!,
        senderName = senderName,
        senderAvatarFallbackColor = relatedUserFallbackColor ?: userFallbackColor!!,
        parentId = parentId,
        commentIds = emptyList(),
        photos = emptyList(),
        reactions = emptyList(),
        sentAt =
            Instant
                .fromEpochMilliseconds(
                    sentAt,
                ).toLocalDateTime(TimeZone.currentSystemDefault()),
        editedAt =
            if (editedAt != null) {
                Instant
                    .fromEpochMilliseconds(
                        editedAt,
                    ).toLocalDateTime(TimeZone.currentSystemDefault())
            } else {
                null
            },
    )

fun Reaction.toDTO(): LocalMessageReactionDto =
    LocalMessageReactionDto(
        id = id,
        reactorId = reactorId,
        symbol = symbol,
    )

private fun Message.mapToRemoteRequest(): SendMessageRequest =
    SendMessageRequest(
        params =
            SendMessageRequestParams.New(
                id = id,
                idempotencyId = "",
                conversationId = conversationId,
                senderId = relatedSenderId ?: userSenderId!!,
                sentAt = sentAt,
                parentId = parentId,
            ),
        payload =
            SendMessageRequestPayload(
                text = text,
            ),
    )

fun QueryImages.toDTO(): LocalImageQueryDto =
    LocalImageQueryDto(
        id = id,
        url = url,
        altText = altText,
        description = description,
    )

fun MessagesQueryResponseDto.toEntity(userResourceId: String): Message =
    Message(
        id = id,
        conversationId = conversationId,
        parentId = parentId,
        text = text,
        senderName = senderName,
        sentAt = sentAt,
        editedAt = editedAt,
        createdAt = Clock.System.now().toEpochMilliseconds(),
        updatedAt = null,
        deletedAt = null,
        lastSyncedWithRemoteAt = null,
        relatedSenderId = if (senderId != userResourceId) senderId else null,
        userSenderId = if (senderId == userResourceId) senderId else null,
    )
