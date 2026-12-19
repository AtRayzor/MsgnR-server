package dev.timray.messager.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.data.remote.contracts.BulkQuery
import dev.timray.messager.data.remote.contracts.conversation.ConversationQueryResponse
import dev.timray.messager.data.remote.contracts.conversation.GroupMemberQueryResponse
import dev.timray.messager.data.remote.contracts.conversation.MessagesQueryResponse
import dev.timray.messager.services.data.remote.clients.ApiClient
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
internal class ConversationEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient(
        baseUrl = networkAddresses.apiUrl,
        httpClient,
    ) {
    suspend fun bulkQueryConversations(query: BulkQuery) =
        post<List<ConversationQueryResponse>, BulkQuery>("/conversations:bulk-query", query)

    suspend fun bulkQueryMessages(query: BulkQuery) =
        post<List<MessagesQueryResponse>, BulkQuery>("/conversations/messages:bulk-query", query)

    suspend fun bulkQueryGroupMembers(query: BulkQuery) =
        post<List<GroupMemberQueryResponse>, BulkQuery>("/conversations/members:bulk-query", query)
}
