package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.hub.ServerToClientMessage
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.formatDateAndTime
import dev.timray.messager.utils.formatDisplayTimeOffset

fun ServerToClientMessage.toDTO(): MessagesQueryResponseDto {
    val (sentAtDate, sentAtTime) = formatDateAndTime(sentAt)
    return MessagesQueryResponseDto(
        id = messageId,
        text = text,
        senderName = senderDisplayName,
        sentAtDate = sentAtDate,
        sentAtTime = sentAtTime,
        editedAt = if (editedAt != null) formatDisplayTimeOffset(editedAt) else null,
        senderId = senderId
    )
}