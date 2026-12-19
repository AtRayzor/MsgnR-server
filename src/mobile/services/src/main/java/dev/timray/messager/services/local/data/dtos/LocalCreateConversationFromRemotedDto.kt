package dev.timray.messager.services.local.data.dtos

data class LocalCreateConversationFromRemotedDto(
    val groupId: String,
    val sharedId: String,
    val ownerId: String,
    val groupName: String? = null,
    val groupFallbackColor: String,
    val memberIds: List<String>,
)
