package dev.timray.messager.services.connection

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.events.NetworkEvent
import dev.timray.messager.services.remote.data.repositories.RemoteUtilityRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalAtomicApi::class)
@Inject
@SingleIn(AppScope::class)
internal class ServerMonitor(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val utilityRepository: RemoteUtilityRepository,
    private val eventDispatcher: EventDispatcher,
) {
    private val lastEmittedEvent = AtomicReference<NetworkEvent?>(null)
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
                ensureActive()
                try {
                    when (utilityRepository.checkConnection()) {
                        is RepositoryResponse.Error<*>
                        if lastEmittedEvent.load() !is NetworkEvent.ServerConnectionCheckFailed -> {
                            eventDispatcher.dispatch(
                                NetworkEvent.ServerConnectionCheckFailed,
                            )
                            lastEmittedEvent.store(NetworkEvent.ServerConnectionCheckFailed)
                        }

                        is RepositoryResponse.Success<*>
                        if lastEmittedEvent.load() !is NetworkEvent.ServerConnectionCheckPassed -> {
                            eventDispatcher.dispatch(
                                NetworkEvent.ServerConnectionCheckPassed,
                            )
                            lastEmittedEvent.store(NetworkEvent.ServerConnectionCheckPassed)
                        }

                        else -> {}
                    }
                } catch (exc: Throwable) {
                    if (lastEmittedEvent.load() is NetworkEvent.ServerConnectionCheckFailed) {
                        return@launch
                    }
                    eventDispatcher.dispatch(NetworkEvent.ServerConnectionCheckFailed)
                    lastEmittedEvent.store(NetworkEvent.ServerConnectionCheckFailed)
                } finally {
                    delay(25.seconds)
                }
            }
        }
}
