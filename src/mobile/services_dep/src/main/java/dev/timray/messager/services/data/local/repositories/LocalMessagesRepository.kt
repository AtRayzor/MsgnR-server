package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.messages.MessageQueryResponseDto
import dev.timray.messager.services.data.local.db.Message
import dev.timray.messager.services.data.local.dtos.LocalMessageQueryDto
import dev.timray.messager.services.data.local.dtos.LocalUpdateMessageFromRemoteDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface LocalMessagesRepository {
    suspend fun getLatestMessageTime(): Long

    suspend fun insert(message: MessageQueryResponseDto)

    suspend fun bulkInsert(messages: List<Message>)

    suspend fun update(dto: LocalUpdateMessageFromRemoteDto)

    suspend fun bulkUpdate(dtos: List<LocalUpdateMessageFromRemoteDto>)

    suspend fun queryMessages(
        conversationId: String,
        after: Long,
    ): List<LocalMessageQueryDto>

    context(coroutineScope: CoroutineScope)
    suspend fun queryMessagesAsFlow(
        conversationId: String,
        after: Long,
    ): Flow<List<LocalMessageQueryDto>>
}
