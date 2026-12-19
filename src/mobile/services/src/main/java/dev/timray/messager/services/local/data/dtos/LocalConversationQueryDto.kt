package dev.timray.messager.services.local.data.dtos

import kotlinx.datetime.LocalDateTime

data class LocalConversationQueryDto(
    val id: String,
    val group: Group,
    val members: List<GroupMember>,
    val latestMessage: LatestMessage?,
) {
    data class Group(
        val id: String,
        val name: String?,
        val groupFallbackColor: String,
        val displayPhoto: LocalImageQueryDto?,
    )

    data class GroupMember(
        val memberId: String,
        val displayName: String?,
        val avatarPhoto: LocalImageQueryDto?,
    )

    data class LatestMessage(
        val id: String,
        val text: String,
        val senderName: String,
        val sentAt: LocalDateTime,
        val editedAt: LocalDateTime?,
    )
}
