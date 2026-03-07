package dev.timray.messager.data.contracts.conversations


data class UserConversationsEndpointResponseModel(
    val id: String,
    val groupId: String,
    val groupName: String?,
    val latestMessage: LatestMessageModel?
) {
    data class LatestMessageModel(
        val id: String,
        val text: String,
        val senderName: String,
        val sentAt: Long,
        val editedAt: Long?
    )
}

