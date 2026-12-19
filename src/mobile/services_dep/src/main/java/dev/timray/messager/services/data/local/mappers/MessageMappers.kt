package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.services.data.local.db.Message
import dev.timray.messager.services.data.local.db.QueryImages
import dev.timray.messager.services.data.local.db.Reaction
import dev.timray.messager.services.data.local.db.SyncStatus
import dev.timray.messager.services.data.local.dtos.LocalMessageQueryDto
import dev.timray.messager.services.data.local.dtos.LocalMessageReactionDto
import dev.timray.messager.services.data.local.dtos.LocalUpdateMessageFromRemoteDto
import dev.timray.messager.services.data.remote.contracts.messages.MessagesQueryResponse
import dev.timray.messager.utils.epochMillisToLocalDateTime
import dev.timray.messager.utils.epochMillisToLocalDateTimeOrNull
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
fun MessagesQueryResponse.toEntity() =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { createdAt ->
            Message(
                id = Uuid.generateV7().toString(),
                idempotencyId = idempotencyId,
                remoteId = id,
                conversationId = conversationId,
                text = text,
                senderId = senderId,
                parentId = parentId,
                senderName = senderName,
                createdAt = createdAt,
                sentAt = sentAt,
                editedAt = null,
                deletedAt = null,
                updatedAt = null,
                syncStatus = SyncStatus.NONE,
                lastSyncedAt = createdAt,
            )
        }

fun MessagesQueryResponse.toUpdateDTO() =
    LocalUpdateMessageFromRemoteDto(
        remoteId = id,
        editedAt = editedAt!!,
        text = text,
    )

fun List<MessagesQueryResponse>.toMessageEntities() = map { model -> model.toEntity() }

fun List<MessagesQueryResponse>.toUpdateMessageDTOs() = map { model -> model.toUpdateDTO() }

fun createMessageDto(
    message: Message,
    reactions: List<Reaction>,
    images: List<QueryImages>,
    commentIds: List<String>,
) = LocalMessageQueryDto(
    id = message.id,
    conversationId = message.conversationId,
    text = message.text,
    senderId = message.senderId,
    senderName = message.senderName,
    parentId = message.parentId,
    commentIds = commentIds,
    photos = images.map { i -> i.toDTO() },
    reactions = reactions.map { r -> r.toDTO() },
    sentAt = epochMillisToLocalDateTime(message.sentAt),
    editedAt = epochMillisToLocalDateTimeOrNull(message.editedAt),
    parentMessage = null,
)

fun Reaction.toDTO() =
    LocalMessageReactionDto(
        id = id,
        reactorId = reactorId,
        symbol = symbol,
    )
