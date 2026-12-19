package dev.timray.messager.services.connection

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.repositories.RemoteUtilityRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerMonitor
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
        private val utilityRepository: RemoteUtilityRepository,
        private val networkEventDispatcher: NetworkEventDispatcher,
    ) {
        private var monitorJob: Job? = null

        fun start() {
            monitorJob = createJob()
        }

        fun stop() {
            monitorJob?.cancel()
            monitorJob = null
        }

        private fun createJob() =
            coroutineScope.launch(context = ioDispatcher) {
                while (true) {
                    if (utilityRepository.checkConnection() is RepositoryResponse.Success<*, *>) {
                        networkEventDispatcher.dispatch(NetworkEvent.ServerConnectionCheckPassed)
                    } else {
                        networkEventDispatcher.dispatch(NetworkEvent.ServerConnectionCheckFailed)
                    }
                }
            }
    }
