package dev.timray.messager.services.data.repositories

import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.UtilityEndpointsApi
import dev.timray.messager.services.data.remote.repositories.RemoteUtilityRepository
import jakarta.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Singleton

@Singleton
internal class RemoteUtilityRepositoryImpl
    @Inject
    constructor(
        @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
        private val endpointsApi: UtilityEndpointsApi,
    ) : RemoteUtilityRepository {
        override suspend fun checkConnection() =
            withContext(ioDispatcher) {
                endpointsApi.checkConnection().toRepositoryResponse()
            }
    }
