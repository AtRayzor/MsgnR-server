package dev.timray.messager.services.remote.network.notification

import android.util.Log
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.services.local.data.installation.ClientIdStore
import dev.timray.messager.services.local.data.installation.runOnClientId
import dev.timray.messager.services.remote.data.connections.HubConnectionManager
import dev.timray.messager.services.remote.data.connections.HubConnectionManagerFactory
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.timray.messager.services.state.AppStateProvider
import dev.timray.messager.services.state.ConnectionState
import dev.timray.messager.utils.createJob
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface NotificationListener {
    fun start()

    fun stop()
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class NotificationListenerImpl(
    private val factory: HubConnectionManagerFactory,
    @AppCoroutineScope private val parentCoroutineScope: CoroutineScope,
    @DefaultCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    private val clientIdStore: ClientIdStore,
    private val appStateProvider: AppStateProvider,
    private val notificationPublisher: NotificationPublisher,
) : NotificationListener {
    private val syncLock = Any()
    private var notificationScope: CoroutineScope? = null

    @Volatile
    private var hubConnectionManager: HubConnectionManager? = null

    private val lock = Mutex()

    @Volatile
    private var job: Job? = null

    override fun start() =
        synchronized(syncLock) {
            if (notificationScope != null) {
                return@synchronized
            }

            parentCoroutineScope
                .newCoroutineScope()
                .apply {
                    notificationScope = this

                    launch {
                        clientIdStore.runOnClientId {
                            startStateListener()
                            connectConditionally(appStateProvider.state)
                        }
                    }
                }
        }

    override fun stop() =
        synchronized(syncLock) {
            notificationScope?.cancel()
            notificationScope = null
            job = null
        }

    context(scope: CoroutineScope)
    private fun startStateListener() {
        job =
            scope.launch {
                appStateProvider.stateFlow.distinctUntilChanged().collect { state ->
                    connectConditionally(state)
                }
            }
    }

    private suspend fun connectConditionally(
        appState: AppState,
        beforeConnect: CoroutineScope.(HubConnectionManager) -> Unit = { },
    ) = lock.withLock {
        coroutineScope {
            hubConnectionManager?.closeConnection()
            hubConnectionManager = null

            if (appState.connection !is ConnectionState.ServerAvailable) {
                return@coroutineScope
            }

            when (appState.account) {
                is AccountState.Authorized -> {
                    factory.createAuthorized(clientIdStore.clientId).run {
                        hubConnectionManager = this
                        runCatching {
                            listenToSecureNotifications().join()
                            beforeConnect(this)
                            connect()
                        }.onFailure { tr ->
                            if (tr is CancellationException) {
                                ensureActive()
                            }
                        }
                    }
                }

                else -> {
                    factory.create(clientIdStore.clientId).run {
                        hubConnectionManager = this
                        runCatching {
                            listenToPublicNotifications().join()
                            beforeConnect(this)
                            connect()
                        }.onFailure { tr ->
                            if (tr is CancellationException) {
                                ensureActive()
                            }
                        }
                    }
                }
            }
        }
    }

    context(scope: CoroutineScope, hubConnectionManager: HubConnectionManager)
    private fun listenToPublicNotifications(): Job =
        scope
            .createJob()
            .let { collectionJob ->
                scope.run {
                    launch {
                        hubConnectionManager.run {
                            publicNotificationFlow
                                .onStart {
                                    Log.d(
                                        "NotificationListener",
                                        "Started listening to public notifications.",
                                    )
                                    collectionJob.complete()
                                }.collect { notificationDto ->
                                    notificationPublisher.publish(notificationDto)
                                }
                        }
                    }
                }
                collectionJob
            }

    context(scope: CoroutineScope, hubConnectionManager: HubConnectionManager)
    private fun listenToSecureNotifications(): Job =
        scope
            .createJob()
            .let { collectionJob ->
                scope.run {
                    launch {
                        hubConnectionManager.run {
                            merge(notificationSharedFlow, notificationSharedFlow)
                                .onStart { collectionJob.complete() }
                                .collect { notificationDto ->
                                    notificationPublisher.publish(notificationDto)
                                }
                        }
                    }
                    collectionJob
                }
            }
}
