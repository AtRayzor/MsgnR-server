package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.conversations.ConversationQueryDto
import dev.timray.messager.data.remote.dtos.conversations.CreateConversationCommandDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.ConversationEndpointApi
import dev.timray.messager.services.data.remote.mappings.toCommand
import dev.timray.messager.services.data.remote.mappings.toQuery
import dev.timray.messager.services.data.remote.repositories.RemoteConversationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RemoteConversationRepositoryImpl
    @Inject
    constructor(
        private val endpointsApi: ConversationEndpointApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteConversationRepository {
        override suspend fun createConversation(dto: CreateConversationCommandDto) =
            withContext(dispatcher) {
                endpointsApi.createConversation(dto.toCommand()).toRepositoryResponse()
            }

        override suspend fun queryConversation(dto: ConversationQueryDto) =
            withContext(dispatcher) {
                endpointsApi.queryConversation(dto.toQuery()).toRepositoryResponse()
            }
    }
