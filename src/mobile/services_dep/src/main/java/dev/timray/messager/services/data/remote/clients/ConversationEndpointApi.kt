package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.conversations.ConversationQuery
import dev.timray.messager.services.data.remote.contracts.conversations.ConversationQueryResponse
import dev.timray.messager.services.data.remote.contracts.conversations.CreateConversationCommand
import io.ktor.client.HttpClient
import javax.inject.Inject

class ConversationEndpointApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient(baseUrl, httpClient) {
        suspend fun createConversation(command: CreateConversationCommand) =
            post<Unit, CreateConversationCommand>("/conversation:create", command)

        suspend fun queryConversation(query: ConversationQuery) =
            post<ConversationQueryResponse, ConversationQuery>("/conversation:query", query)
    }
