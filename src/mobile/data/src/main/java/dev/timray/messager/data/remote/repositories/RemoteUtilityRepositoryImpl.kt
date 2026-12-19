package dev.timray.messager.data.remote.repositories

import dev.timray.messager.data.remote.clients.UtilityEndpointsApi
import dev.timray.messager.data.remote.mappings.toRepositoryResponse
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.remote.data.repositories.RemoteUtilityRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@ContributesBinding(AppScope::class)
internal class RemoteUtilityRepositoryImpl(
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val endpointsApi: UtilityEndpointsApi,
) : RemoteUtilityRepository {
    override suspend fun checkConnection() =
        withContext(ioDispatcher) {
            mapExceptions {
                endpointsApi.checkConnection().toRepositoryResponse()
            }
        }
}
