package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.clients.SyncEndpointsApi
import dev.timray.messager.data.remote.mappings.toRepositoryResponse
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.remote.data.dtos.SyncCommandDto
import dev.timray.messager.services.remote.data.repositories.RemoteSyncRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(AppScope::class, binding = binding<RemoteSyncRepository>())
class SyncRepositoryImpl(
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val endpointsApi: SyncEndpointsApi,
) : RemoteSyncRepository {
    override suspend fun sync(dto: SyncCommandDto): RepositoryResponse<Unit> =
        withContext(ioDispatcher) {
            mapExceptions {
                endpointsApi.sync(dto.path, dto.json).toRepositoryResponse()
            }
        }
}
