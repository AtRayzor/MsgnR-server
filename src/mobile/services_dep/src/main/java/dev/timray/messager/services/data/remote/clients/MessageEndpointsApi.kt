package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.messages.AddMessageReactionCommand
import dev.timray.messager.services.data.remote.contracts.messages.BulkSendMessagesRequest
import dev.timray.messager.services.data.remote.contracts.messages.MessageQuery
import dev.timray.messager.services.data.remote.contracts.messages.MessagesQueryResponse
import dev.timray.messager.services.data.remote.contracts.messages.RemoveMessageReactionCommand
import dev.timray.messager.services.data.remote.contracts.messages.SendMessageRequest
import io.ktor.client.HttpClient
import javax.inject.Inject

class MessageEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient(baseUrl, httpClient) {
        suspend fun sendMessage(request: SendMessageRequest) = post<Unit, SendMessageRequest>("/message:send", request)

        suspend fun bulkSendMessage(request: BulkSendMessagesRequest) = post<Unit, BulkSendMessagesRequest>("/messages:bulk-send", request)

        suspend fun queryMessage(query: MessageQuery) = post<MessagesQueryResponse, MessageQuery>("/message:query", query)

        suspend fun addReaction(command: AddMessageReactionCommand) =
            post<Unit, AddMessageReactionCommand>("/messages/reaction:add", command)

        suspend fun removeReaction(command: RemoveMessageReactionCommand) =
            post<Unit, RemoveMessageReactionCommand>("/messages/reaction:remove", command)
    }
