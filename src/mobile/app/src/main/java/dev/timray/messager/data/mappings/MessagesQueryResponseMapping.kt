package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.conversations.MessagesQueryEndpointResponseModel
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.formatDisplayTime


fun List<MessagesQueryEndpointResponseModel>.toDTOs() = map { mapToDto(it) }

private fun mapToDto(model: MessagesQueryEndpointResponseModel) =
    MessagesQueryResponseDto(
        id = model.id,
        text = model.text,
        senderId = model.senderId,
        senderName = model.senderName,
        sentAt = formatDisplayTime(model.sentAt),
        editedAt = if (model.editedAt != null) formatDisplayTime(model.sentAt) else null,
    )