package dev.timray.messager.services.local.data.dtos

import dev.timray.messager.utils.toUrlSafeBase64
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class LocalCreateConversationDto(
    val id: String = Uuid.generateV7().toUrlSafeBase64(),
    val groupId: String = Uuid.generateV7().toUrlSafeBase64(),
    val ownerId: String,
    val groupName: String? = null,
    val userMemberId: String,
    val otherMemberIds: List<String>,
    val resourceCreatedAt: Long = Clock.System.now().toEpochMilliseconds(),
)
