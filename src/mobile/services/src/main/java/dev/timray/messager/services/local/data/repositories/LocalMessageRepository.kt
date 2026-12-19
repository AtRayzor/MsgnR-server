package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.services.local.data.dtos.LocalCreateMessageCommandDto
import dev.timray.messager.services.local.data.dtos.LocalMessageQueryDto
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto
import kotlinx.coroutines.flow.Flow

interface LocalMessageRepository {
    suspend fun sendMessage(dto: LocalCreateMessageCommandDto)

    suspend fun insertFromRemote(dtos: List<MessagesQueryResponseDto>)

    suspend fun insertFromRemote(dto: MessagesQueryResponseDto)

    suspend fun queryChatMessages(conversationId: String): List<LocalMessageQueryDto>

    fun queryChatMessagesAsFlow(conversationId: String): Flow<List<LocalMessageQueryDto>>
}
