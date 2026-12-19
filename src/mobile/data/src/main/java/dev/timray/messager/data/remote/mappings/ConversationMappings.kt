package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.local.db.Conversation
import dev.timray.messager.data.local.db.MemberJunction
import dev.timray.messager.data.remote.contracts.conversation.ConversationQueryResponse
import dev.timray.messager.data.remote.contracts.conversation.GroupMemberQueryResponse
import dev.timray.messager.services.local.data.dtos.ChatType
import dev.timray.messager.services.remote.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import kotlin.time.Clock

internal fun ConversationQueryResponse.toDTO(): ConversationQueryResponseDto =
    ConversationQueryResponseDto(
        id = id,
        groupId = groupId,
        ownerId = ownerId,
        groupName = groupName,
        groupMemberIds = groupMemberIds,
        messageCount = messageCount,
        fallbackColor = fallbackColor,
    )

internal fun ConversationQueryResponseDto.toEntity(): Conversation =
    Conversation(
        id = id,
        sharedId = "",
        groupId = groupId,
        ownerId = ownerId,
        groupName = groupName,
        groupFallbackColor = fallbackColor,
        type = getChatType(),
        createdAt = Clock.System.now().toEpochMilliseconds(),
        updatedAt = null,
        deletedAt = null,
        resourceCreatedAt = 0,
        resourceUpdatedAt = null,
        resourceSoftDeletedAt = null,
    )

internal fun ConversationQueryResponseDto.getMemberEntities(
    resourceId: String,
): List<MemberJunction> =
    groupMemberIds.filter { memberId -> memberId != resourceId }.map { memberId ->
        MemberJunction(
            conversationId = id,
            memberId = memberId,
            userMemberId = null,
        )
    } +
        MemberJunction(
            conversationId = id,
            memberId = null,
            userMemberId = resourceId,
        )

internal fun GroupMemberQueryResponse.toDTO(): GroupMemberQueryResponseDto =
    GroupMemberQueryResponseDto(
        id = id,
        resourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        avatarPhoto = avatarPhoto?.toDTO(),
        fallbackColor = fallbackColor,
    )

private fun ConversationQueryResponseDto.getChatType() =
    when {
        groupName != null -> ChatType.GROUP
        groupMemberIds.size == 2 -> ChatType.PAIR
        else -> error("")
    }
