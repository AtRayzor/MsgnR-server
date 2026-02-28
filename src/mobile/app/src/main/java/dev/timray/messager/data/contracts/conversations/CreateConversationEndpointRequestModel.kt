package dev.timray.messager.data.contracts.conversations

data class CreateConversationEndpointRequestModel(
    val ownerId: String,
    val initialMemberIds: List<String>,
    val groupName: String?
)
