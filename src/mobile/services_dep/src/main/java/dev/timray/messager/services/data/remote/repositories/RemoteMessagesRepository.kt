package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.messages.AddMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.MessageQueryResponseDto
import dev.timray.messager.data.remote.dtos.messages.RemoveMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.SendMessageRequestDto

interface RemoteMessagesRepository {
    suspend fun sendMessage(dto: SendMessageRequestDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun queryMessage(
        dto: dev.timray.messager.data.remote.dtos.messages.MessageQueryDto,
    ): RepositoryResponse<MessageQueryResponseDto, RepositoryError>

    suspend fun addReaction(dto: AddMessageReactionCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun removeReaction(dto: RemoveMessageReactionCommandDto): RepositoryResponse<Unit, RepositoryError>
}
