package dev.timray.messager.services.data.connections

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.AccessTokenProvider
import dev.timray.messager.services.remote.data.connections.HubConnectionManager
import dev.timray.messager.services.remote.data.connections.HubConnectionManagerFactory
import dev.timray.srk.HubConnection
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Inject
@ContributesBinding(AppScope::class, binding = binding<HubConnectionManagerFactory>())
internal class HubConnectionManagerFactoryImpl(
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val accessTokenProvider: AccessTokenProvider,
    private val networkAddresses: NetworkAddresses,
    private val json: Json,
) : HubConnectionManagerFactory {
    private val lock = Any()
    private val accessTokenSource: suspend () -> String = {
        accessTokenProvider.tokenFlow.first()
    }

    private var hubConnectionManager: HubConnectionManager? = null

    override fun create(installationId: String): HubConnectionManager =
        synchronized(lock) {
            val connectionManager = hubConnectionManager ?: createCore(installationId = installationId)
            hubConnectionManager = connectionManager

            return connectionManager
        }

    override fun createAuthorized(clientId: String): HubConnectionManager {
        val connectionManager = hubConnectionManager ?: createCore(clientId, requireAuthorization = true)
        hubConnectionManager = connectionManager

        return connectionManager
    }

    private fun createCore(
        installationId: String,
        requireAuthorization: Boolean = false,
    ): HubConnectionManager {
        val connection = buildConnection(installationId, requireAuthorization)
        val connectionProvider = HubConnectionProvider(connection)

        return HubConnectionManagerImpl(
            hubConnectionProvider = connectionProvider,
        )
    }

    private fun buildConnection(
        clientId: String,
        requireAuthorization: Boolean = false,
    ): HubConnection {
        val route = networkAddresses.hubUrl

        return HubConnection(route) {
            headers["Client-Id"] = clientId
            keepAliveInterval = 10.seconds
            serverTimeout = 10.minutes
            json = this@HubConnectionManagerFactoryImpl.json
            withAutomaticReconnect()

            accessTokenProvider {
                if (requireAuthorization) {
                    accessTokenSource()
                } else {
                    null
                }
            }
        }
    }
}
