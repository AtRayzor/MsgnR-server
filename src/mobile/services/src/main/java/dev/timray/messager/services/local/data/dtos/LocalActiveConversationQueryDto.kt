package dev.timray.messager.services.local.data.dtos

data class LocalActiveConversationQueryDto(
    val id: String,
    val ownerId: String,
    val group: Group,
    val type: ChatType,
) {
    data class GroupMember(
        val memberId: String,
        val displayName: String?,
        val avatarPhoto: LocalImageQueryDto?,
    )

    data class Group(
        val id: String,
        val name: String?,
        val displayPhoto: LocalImageQueryDto?,
        val fallbackColor: String,
        val members: List<GroupMember>,
    )
}
