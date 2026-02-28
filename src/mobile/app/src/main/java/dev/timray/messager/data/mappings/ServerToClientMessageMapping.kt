package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.hub.ServerToClientMessage
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.formatDisplayTime

fun ServerToClientMessage.toDTO() = MessagesQueryResponseDto(
    id = messageId,
    text = text,
    senderName = senderDisplayName,
    sentAt = formatDisplayTime(sentAt),
    editedAt = if (editedAt != null) formatDisplayTime(editedAt) else null,
    senderId = senderId
)