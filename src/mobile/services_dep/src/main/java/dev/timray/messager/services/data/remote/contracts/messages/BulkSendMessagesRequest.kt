package dev.timray.messager.services.data.remote.contracts.messages

data class BulkSendMessagesSubRequest(
    val params: List<SendMessageRequestParams.InExistingConversation>,
    val payload: SendMessageRequestPayload,
)

data class BulkSendMessagesRequest(
    val subRequests: List<BulkSendMessagesSubRequest>,
)
