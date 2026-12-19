package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.remote.contracts.conversation.MessageReactionQueryResponse
import dev.timray.messager.data.remote.contracts.conversation.MessagesQueryResponse
import dev.timray.messager.services.remote.data.dtos.conversations.MessageReactionQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto

internal fun MessagesQueryResponse.toDTO(): MessagesQueryResponseDto =
    MessagesQueryResponseDto(
        id = id,
        idempotencyId = "",
        conversationId = conversationId,
        text = text,
        senderId = senderId,
        parentId = parentId,
        commentIds = commentIds,
        senderName = senderName,
        sentAt = sentAt,
        editedAt = editedAt,
        photos = photos.map { ph -> ph.toDTO() },
        reactions = reactions.map { reaction -> reaction.toDTO() },
    )

internal fun MessageReactionQueryResponse.toDTO(): MessageReactionQueryResponseDto =
    MessageReactionQueryResponseDto(
        messageId = messageId,
        reactorId = reactorId,
        symbol = symbol,
    )
