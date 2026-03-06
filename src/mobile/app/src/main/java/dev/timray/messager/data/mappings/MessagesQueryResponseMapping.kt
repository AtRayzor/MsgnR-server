package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.conversations.MessagesQueryEndpointResponseModel
import dev.timray.messager.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.formatDateAndTime
import dev.timray.messager.utils.formatDisplayTimeOffset


fun List<MessagesQueryEndpointResponseModel>.toDTOs() = map { mapToDto(it) }

private fun mapToDto(model: MessagesQueryEndpointResponseModel): MessagesQueryResponseDto {
    val (sentAtDate, sentAtTime) = formatDateAndTime(model.sentAt)
    return MessagesQueryResponseDto(
        id = model.id,
        text = model.text,
        senderId = model.senderId,
        senderName = model.senderName,
        sentAtDate = sentAtDate,
        sentAtTime = sentAtTime,
        editedAt =
            if (model.editedAt != null)
                formatDisplayTimeOffset(model.sentAt)
            else null,
    )
}