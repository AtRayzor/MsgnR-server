package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.conversations.ConversationQueryDto
import dev.timray.messager.data.remote.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.data.remote.dtos.conversations.CreateConversationCommandDto

interface RemoteConversationRepository {
    suspend fun createConversation(dto: CreateConversationCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun queryConversation(dto: ConversationQueryDto): RepositoryResponse<ConversationQueryResponseDto, RepositoryError>
}
