package dev.timray.messager.services.data.connections

import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.TransportEnum
import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.UserManager
import dev.timray.messager.services.account.AccessTokenProvider
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationRequest
import io.reactivex.rxjava3.core.Single
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx3.await
import javax.inject.Inject
import javax.inject.Singleton

interface HubConnectionManager {
    val notificationSharedFlow: SharedFlow<NotificationRequest>

    fun closeConnection()
}

@Singleton
internal class HubConnectionManagerFactoryImpl
    @Inject
    constructor(
        private val userManager: UserManager,
        @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
        private val accessTokenProvider: AccessTokenProvider,
        private val networkAddresses: NetworkAddresses,
    ) : HubConnectionManagerFactory {
        private val accessTokenSource: () -> String = {
            accessTokenProvider.token.key
        }

        private var hubConnectionManager: HubConnectionManager? = null

        override fun getOrCreate(installationId: String): HubConnectionManager {
            val connectionManager = hubConnectionManager ?: create(installationId)
            hubConnectionManager = connectionManager

            return connectionManager
        }

        private fun create(installationId: String): HubConnectionManager {
            val connection = buildConnection()
            val connectionProvider = HubConnectionProvider(connection, userManager = userManager)

            return HubConnectionManagerImpl(
                hubConnectionProvider = connectionProvider,
                connectionScope = CoroutineScope(ioDispatcher),
                installationId = installationId,
            )
        }

        private fun buildConnection(): HubConnection {
            val route = networkAddresses.hubUrl

            return HubConnectionBuilder
                .create(route)
                .withTransport(TransportEnum.WEBSOCKETS)
                .withAccessTokenProvider(Single.defer { Single.fromCallable { accessTokenSource() } })
                .withKeepAliveInterval(120_000)
                .build()
        }
    }

class HubConnectionProvider(
    val hubConnection: HubConnection,
    private val userManager: UserManager,
) {
    suspend fun connect(installationId: String) =
        coroutineScope {
            launch {
                startConnection(installationId)
            }

            launch {
                createConnectionClosedFlow().collect {
                    startConnection(installationId)
                }
            }
        }

    private suspend fun startConnection(installationId: String) {
        userManager.waitForOnboardedUserInfo()
        hubConnection.start().await()
        hubConnection.send(HubConnectionManagerImpl.SEND_INSTALLATION_ID, installationId)
    }

    inline fun <reified T> createSharedFlowIn(
        target: String,
        scope: CoroutineScope,
        started: SharingStarted = SharingStarted.Lazily,
    ) = createFlow<T>(target)
        .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
        .shareIn(scope, started, replay = 1)

    inline fun <reified T> createFlow(target: String) =
        callbackFlow {
            val subscription =
                hubConnection.on(
                    target,
                    { item ->
                        trySend(item)
                    },
                    T::class.java,
                )

            awaitClose {
                subscription?.unsubscribe()
            }
        }

    private fun createConnectionClosedFlow() =
        callbackFlow {
            hubConnection.onClosed { exception ->
                trySend(exception)
            }

            awaitClose { hubConnection.close() }
        }
}

private class HubConnectionManagerImpl(
    private val hubConnectionProvider: HubConnectionProvider,
    private val connectionScope: CoroutineScope,
    private val installationId: String,
) : HubConnectionManager {
    private val connectionJob: Job =
        connectionScope.launch {
            hubConnectionProvider.connect(installationId)
        }

    override val notificationSharedFlow: SharedFlow<NotificationRequest> =
        hubConnectionProvider.createSharedFlowIn<NotificationRequest>(
            RECEIVE_NOTIFICATION_REQUEST,
            connectionScope,
        )

    override fun closeConnection() {
        connectionJob.cancel()
    }

    companion object {
        const val SEND_INSTALLATION_ID = "sendInstallationIdAsync"
        const val RECEIVE_NOTIFICATION_REQUEST = "receiveNotificationRequestAsync"
    }
}
