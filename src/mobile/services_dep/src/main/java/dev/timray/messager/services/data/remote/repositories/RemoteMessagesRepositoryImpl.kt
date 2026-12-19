package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.messages.AddMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.MessageQueryDto
import dev.timray.messager.data.remote.dtos.messages.RemoveMessageReactionCommandDto
import dev.timray.messager.data.remote.dtos.messages.SendMessageRequestDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.MessageEndpointsApi
import dev.timray.messager.services.data.remote.mappings.toCommand
import dev.timray.messager.services.data.remote.mappings.toQuery
import dev.timray.messager.services.data.remote.mappings.toRequest
import dev.timray.messager.services.data.remote.repositories.RemoteMessagesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class RemoteMessagesRepositoryImpl
    @Inject
    constructor(
        private val endpointsApi: MessageEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteMessagesRepository {
        override suspend fun sendMessage(dto: SendMessageRequestDto) =
            withContext(dispatcher) {
                endpointsApi.sendMessage(dto.toRequest()).toRepositoryResponse()
            }

        override suspend fun queryMessage(dto: MessageQueryDto) =
            withContext(dispatcher) {
                endpointsApi.queryMessage(dto.toQuery()).toRepositoryResponse()
            }

        override suspend fun addReaction(dto: AddMessageReactionCommandDto) =
            withContext(dispatcher) {
                endpointsApi.addReaction(dto.toCommand()).toRepositoryResponse()
            }

        override suspend fun removeReaction(dto: RemoveMessageReactionCommandDto) =
            withContext(dispatcher) {
                endpointsApi.removeReaction(dto.toCommand()).toRepositoryResponse()
            }
    }
