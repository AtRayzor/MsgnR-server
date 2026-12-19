package dev.timray.messager.services.data.local.mappers

import dev.timray.messager.services.data.local.db.Conversation
import dev.timray.messager.services.data.local.db.QueryByMemberByResourceId
import dev.timray.messager.services.data.local.db.SyncStatus
import dev.timray.messager.services.data.local.dtos.LocalConversationQueryDto
import dev.timray.messager.services.data.local.dtos.LocalConversationUpdateFromRemoteDto
import dev.timray.messager.services.data.local.dtos.LocalImageQueryDto
import dev.timray.messager.services.data.remote.contracts.conversations.ConversationQueryResponse
import dev.timray.messager.utils.generateClientId
import kotlin.time.Clock

fun ConversationQueryResponse.toEntity() =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { createdAt ->
            Conversation(
                id = generateClientId(),
                remoteId = id,
                groupId = groupId,
                ownerId = ownerId,
                groupName = groupName,
                messageCount = messageCount,
                createdAt = createdAt,
                deletedAt = null,
                updatedAt = null,
                lasySyncedAt = createdAt,
                syncStatus = SyncStatus.NONE,
            )
        }

fun ConversationQueryResponse.toUpdateDto() =
    LocalConversationUpdateFromRemoteDto(
        remoteId = id,
        groupName = groupName!!,
    )

fun QueryByMemberByResourceId.toDto() =
    LocalConversationQueryDto(
        id = id,
        group =
            LocalConversationQueryDto.Group(
                id = groupId,
                name = groupName,
                displayPhoto =
                    if (id__ != null) {
                        LocalImageQueryDto(
                            id = id__,
                            url = url!!,
                            altText = altText!!,
                            description = description,
                        )
                    } else {
                        null
                    },
            ),
        members = emptyList(),
        latestMessage =
            if (id_ != null) {
                LocalConversationQueryDto.LatestMessage(
                    id = id_,
                    text = text!!,
                    senderName = senderName!!,
                    sentAt = sentAt!!,
                    editedAt = editedAt,
                )
            } else {
                null
            },
    )

        /*
        LocalConversationQueryDto.GroupMember(
            memberId = id___,
            id = groupId,
            avatarPhoto =
                if(id__ != null) {
                    LocalImageQueryDto(
                        id = id__,

                    )
                }
            else { null }
         */
