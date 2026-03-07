package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import dev.timray.messager.data.dtos.conversations.UserConversationResponseDto
import dev.timray.messager.utils.formatDisplayTimeOffset

fun List<UserConversationsEndpointResponseModel>.toDTOs() = map { mapToDto(it) }

private fun mapToDto(model: UserConversationsEndpointResponseModel) =
    UserConversationResponseDto(
        id = model.id,
        groupId = model.groupId,
        groupName = model.groupName,
        latestMessage =
            if (model.latestMessage != null)
                UserConversationResponseDto.LatestMessageDto(
                    id = model.latestMessage.id,
                    text = model.latestMessage.text,
                    senderName = model.latestMessage.senderName,
                    sentAt = formatDisplayTimeOffset(model.latestMessage.sentAt),
                    editedAt = if (model.latestMessage.editedAt != null)
                        formatDisplayTimeOffset(model.latestMessage.editedAt) else null
                )
            else null
    )