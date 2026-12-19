package dev.timray.messager.data.local.mappings

import dev.timray.messager.data.local.db.Conversation
import dev.timray.messager.data.local.db.QueryConversation
import dev.timray.messager.data.local.db.QueryConversationByUserId
import dev.timray.messager.data.local.db.QueryRelatedMembers
import dev.timray.messager.data.local.db.QueryUserMember
import dev.timray.messager.data.local.db.RelatedUser
import dev.timray.messager.data.local.db.SyncOutbox
import dev.timray.messager.data.remote.contracts.conversation.CreateConversationCommand
import dev.timray.messager.data.remote.contracts.conversation.CreateConversationCommandParams
import dev.timray.messager.data.remote.contracts.conversation.CreateConversationCommandPayload
import dev.timray.messager.services.data.serialization.messageRJson
import dev.timray.messager.services.local.SyncOperation
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.ChatType
import dev.timray.messager.services.local.data.dtos.LocalActiveConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationDto
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationFromRemotedDto
import dev.timray.messager.services.local.data.dtos.LocalImageQueryDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import dev.timray.messager.utils.toUrlSafeBase64
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
fun LocalCreateConversationDto.toEntity(): Conversation =
    Conversation(
        id = id,
        sharedId = Uuid.generateV7().toUrlSafeBase64(),
        groupId = groupId,
        ownerId = ownerId,
        groupName = groupName,
        createdAt = resourceCreatedAt,
        updatedAt = null,
        deletedAt = null,
        type = getChatType(groupName, otherMemberIds.size + 1),
        resourceCreatedAt = resourceCreatedAt,
        resourceUpdatedAt = null,
        resourceSoftDeletedAt = null,
        groupFallbackColor = "#808080",
    )

private fun getChatType(
    groupName: String?,
    memberCount: Int,
): ChatType =
    when {
        groupName != null -> ChatType.GROUP
        memberCount == 2 -> ChatType.PAIR
        else -> error("A chat must either have a group name or have two members.")
    }

fun LocalCreateConversationDto.createSyncOutboxItem(sharedId: String) =
    SyncOutbox(
        id = 0,
        entityType = SyncEntityType.CHAT,
        operation = SyncOperation.CREATED,
        payload = messageRJson.encodeToString(mapToRemoteRequest(sharedId)),
        changedAt = Clock.System.now().toEpochMilliseconds(),
        syncedAt = null,
        retry = 0,
    )

private fun LocalCreateConversationDto.mapToRemoteRequest(
    sharedId: String,
): CreateConversationCommand =
    CreateConversationCommand(
        params = CreateConversationCommandParams(sharedId = sharedId),
        payload =
            CreateConversationCommandPayload(
                ownerId = ownerId,
                conversationId = id,
                groupId = groupId,
                resourceCreatedAt = resourceCreatedAt,
                initialMemberIds = otherMemberIds,
                groupName = groupName,
            ),
    )

@OptIn(ExperimentalUuidApi::class)
fun LocalCreateConversationFromRemotedDto.toEntity(): Conversation =
    Clock.System
        .now()
        .toEpochMilliseconds()
        .let { createdAt ->
            Conversation(
                id = Uuid.generateV7().toUrlSafeBase64(),
                sharedId = sharedId,
                groupId = groupId,
                ownerId = ownerId,
                groupName = groupName,
                createdAt = createdAt,
                updatedAt = null,
                deletedAt = null,
                resourceCreatedAt = createdAt,
                type = getChatType(groupName, memberIds.size),
                resourceUpdatedAt = null,
                resourceSoftDeletedAt = null,
                groupFallbackColor = groupFallbackColor,
            )
        }

fun QueryConversationByUserId.toDTO(): LocalConversationQueryDto =
    LocalConversationQueryDto(
        id = id,
        group =
            LocalConversationQueryDto.Group(
                id = groupId,
                name = groupName,
                displayPhoto =
                    if (imageId != null) {
                        LocalImageQueryDto(
                            id = imageId,
                            url = url!!,
                            altText = altText!!,
                            description = description,
                        )
                    } else {
                        null
                    },
                groupFallbackColor = groupFallbackColor,
            ),
        members = emptyList(),
        latestMessage =
            if (messageId != null) {
                LocalConversationQueryDto.LatestMessage(
                    id = messageId,
                    text = messageText!!,
                    senderName = senderName!!,
                    sentAt =
                        Instant
                            .fromEpochMilliseconds(
                                sentAt!!,
                            ).toLocalDateTime(TimeZone.currentSystemDefault()),
                    editedAt =
                        if (editedAt != null) {
                            Instant
                                .fromEpochMilliseconds(
                                    editedAt,
                                ).toLocalDateTime(TimeZone.currentSystemDefault())
                        } else {
                            null
                        },
                )
            } else {
                null
            },
    )

fun QueryConversation.toDTO(): LocalActiveConversationQueryDto =
    LocalActiveConversationQueryDto(
        id = id,
        type = type,
        ownerId = ownerId,
        group =
            LocalActiveConversationQueryDto.Group(
                id = groupId,
                name = groupName,
                displayPhoto =
                    if (id_ != null) {
                        LocalImageQueryDto(
                            id = id_,
                            url = url!!,
                            altText = altText!!,
                            description = description,
                        )
                    } else {
                        null
                    },
                members = emptyList(),
                fallbackColor = groupFallbackColor,
            ),
    )

fun QueryRelatedMembers.toConversationMember(): LocalConversationQueryDto.GroupMember =
    LocalConversationQueryDto.GroupMember(
        memberId = resourceId,
        displayName = displayName,
        avatarPhoto =
            imageId?.let { imageId ->
                LocalImageQueryDto(
                    id = imageId,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            },
    )

fun QueryUserMember.toConversationMember(): LocalConversationQueryDto.GroupMember =
    LocalConversationQueryDto.GroupMember(
        memberId = resourceId,
        displayName = displayName,
        avatarPhoto =
            imageId?.let { imageId ->
                LocalImageQueryDto(
                    id = imageId,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            },
    )

fun QueryRelatedMembers.toActiveConversationMember(): LocalActiveConversationQueryDto.GroupMember =
    LocalActiveConversationQueryDto.GroupMember(
        memberId = resourceId,
        displayName = displayName,
        avatarPhoto =
            imageId?.let { imageId ->
                LocalImageQueryDto(
                    id = imageId,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            },
    )

fun QueryUserMember.toActiveConversationMember(): LocalActiveConversationQueryDto.GroupMember =
    LocalActiveConversationQueryDto.GroupMember(
        memberId = resourceId,
        displayName = displayName,
        avatarPhoto =
            imageId?.let { imageId ->
                LocalImageQueryDto(
                    id = imageId,
                    url = url!!,
                    altText = altText!!,
                    description = description,
                )
            },
    )

fun GroupMemberQueryResponseDto.mapToEntity(userId: String): RelatedUser =
    RelatedUser(
        id = id,
        resourceId = resourceId,
        userId = userId,
        accountResourceId = resourceId,
        addressBookId = addressBookId,
        displayName = displayName,
        givenName = givenName,
        familyName = familyName,
        email = email,
        phoneNumber = phoneNumber,
        isContact = false,
        editeAt = null,
        createdAt = Clock.System.now().toEpochMilliseconds(),
        updatedAt = null,
        deletedAt = null,
        fallbackColor = fallbackColor,
    )
