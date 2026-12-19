package dev.timray.messager.services.data.local.repositories

import dev.timray.messager.services.data.local.db.Conversation
import dev.timray.messager.services.data.local.dtos.LocalConversationQueryDto
import dev.timray.messager.services.data.local.dtos.LocalConversationUpdateFromRemoteDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface LocalConversationRepository {
    suspend fun getLastSyncedAtTime(): Long

    suspend fun insert(conversation: Conversation)

    suspend fun bulkInsert(conversations: List<Conversation>)

    suspend fun update(dto: LocalConversationUpdateFromRemoteDto)

    suspend fun bulkUpdate(dtos: List<LocalConversationUpdateFromRemoteDto>)

    suspend fun getUserConversations(): List<LocalConversationQueryDto>

    context(coroutineScope: CoroutineScope)
    fun getUserConversationsFlow(): Flow<List<LocalConversationQueryDto>>
}
