package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.services.local.data.dtos.LocalActiveConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalConversationUpdateFromRemoteDto
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationDto
import dev.timray.messager.services.remote.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import kotlinx.coroutines.flow.Flow

interface LocalConversationRepository {
    fun queryAsFlow(id: String): Flow<LocalActiveConversationQueryDto>

    suspend fun insertNew(dto: LocalCreateConversationDto)

    suspend fun insertFromRemote(dto: ConversationQueryResponseDto)

    suspend fun insertGroupMembersFromRemote(dtos: List<GroupMemberQueryResponseDto>)

    suspend fun insertFromRemote(dtos: List<ConversationQueryResponseDto>)

    suspend fun updateConversation(dtos: LocalConversationUpdateFromRemoteDto)

    suspend fun queryRecentConversations(): List<LocalConversationQueryDto>

    fun queryRecentConversationsAsFlow(): Flow<List<LocalConversationQueryDto>>
}
