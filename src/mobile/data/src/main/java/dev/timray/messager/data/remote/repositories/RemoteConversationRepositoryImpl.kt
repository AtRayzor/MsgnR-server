package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.clients.ConversationEndpointsApi
import dev.timray.messager.data.remote.mappings.mapToRepositoryResponse
import dev.timray.messager.data.remote.mappings.toDTO
import dev.timray.messager.data.remote.mappings.toQuery
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.remote.data.dtos.BulkQueryDto
import dev.timray.messager.services.remote.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.services.remote.data.repositories.RemoteConversationRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(AppScope::class, binding = binding<RemoteConversationRepository>())
internal class RemoteConversationRepositoryImpl(
    private val endpointsApi: ConversationEndpointsApi,
    @IOCoroutineDispatcher private val idDispatcher: CoroutineDispatcher,
) : RemoteConversationRepository {
    override suspend fun bulkQueryConversations(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<ConversationQueryResponseDto>> =
        withContext(idDispatcher) {
            mapExceptions {
                endpointsApi
                    .bulkQueryConversations(dto.toQuery())
                    .mapToRepositoryResponse { responses ->
                        responses.map { resp -> resp.toDTO() }
                    }
            }
        }

    override suspend fun bulkQueryMessages(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<MessagesQueryResponseDto>> =
        withContext(idDispatcher) {
            mapExceptions {
                endpointsApi
                    .bulkQueryMessages(dto.toQuery())
                    .mapToRepositoryResponse { responses ->
                        responses.map { resp -> resp.toDTO() }
                    }
            }
        }

    override suspend fun bulkQueryGroupMembers(
        dto: BulkQueryDto,
    ): RepositoryResponse<List<GroupMemberQueryResponseDto>> =
        withContext(idDispatcher) {
            mapExceptions {
                endpointsApi
                    .bulkQueryGroupMembers(dto.toQuery())
                    .mapToRepositoryResponse { responses ->
                        responses.map { resp -> resp.toDTO() }
                    }
            }
        }
}
