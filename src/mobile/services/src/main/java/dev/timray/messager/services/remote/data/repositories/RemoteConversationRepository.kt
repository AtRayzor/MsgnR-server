package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.services.remote.data.dtos.BulkQueryDto
import dev.timray.messager.services.remote.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto

interface RemoteConversationRepository {
    suspend fun bulkQueryConversations(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<ConversationQueryResponseDto>>

    suspend fun bulkQueryMessages(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<MessagesQueryResponseDto>>

    

    suspend fun bulkQueryGroupMembers(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<GroupMemberQueryResponseDto>>
}
