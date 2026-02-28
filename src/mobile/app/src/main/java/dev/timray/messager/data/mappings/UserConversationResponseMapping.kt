package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.utils.formatDisplayTime

fun List<UserConversationsEndpointResponseModel>.toDTOs() = map { mapToDto(it) }

private fun mapToDto(model: UserConversationsEndpointResponseModel) =
    UserConversationResponseDto(
        id = model.id,
        groupId = model.groupId,
        groupName = model.groupName,
        latestMessage = UserConversationResponseDto.LatestMessageDto(
            id = model.latestMessage.id,
            text = model.latestMessage.text,
            senderName = model.latestMessage.senderName,
            sentAt = formatDisplayTime(model.latestMessage.sentAt),
            editedAt = if (model.latestMessage.editedAt != null)
                formatDisplayTime(model.latestMessage.editedAt) else null
        )
    )