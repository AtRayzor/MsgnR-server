package dev.timray.messager.services.connection

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.events.NetworkEvent
import dev.timray.messager.utils.newCoroutineScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi

@OptIn(ExperimentalAtomicApi::class)
@Inject
@SingleIn(AppScope::class)
internal class ConnectionMonitor(
    @AppCoroutineScope coroutineScope: CoroutineScope,
    @IOCoroutineDispatcher dispatcher: CoroutineDispatcher,
    private val context: Context,
    private val eventDispatcher: EventDispatcher,
) {
    private val lastEmittedEvent = AtomicReference<NetworkEvent?>(null)
    private val connectionMonitorScope = coroutineScope.newCoroutineScope(dispatcher)
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    fun run() {
        networkCallback =
            networkCallback
                ?: (
                    context
                        .getSystemService(
                            Context.CONNECTIVITY_SERVICE,
                        ) as ConnectivityManager
                ).run {
                    val callback =
                        object : ConnectivityManager.NetworkCallback() {
                            override fun onAvailable(network: Network) {
                                super.onAvailable(network)
                            }

                            override fun onCapabilitiesChanged(
                                network: Network,
                                networkCapabilities: NetworkCapabilities,
                            ) {
                                connectionMonitorScope.launch {
                                    if (
                                        !networkCapabilities.hasCapability(
                                            NetworkCapabilities.NET_CAPABILITY_INTERNET,
                                        )
                                    ) {
                                        if (lastEmittedEvent.load()
                                                is NetworkEvent.ConnectionNotFound
                                        ) {
                                            return@launch
                                        }

                                        eventDispatcher.dispatch(NetworkEvent.ConnectionNotFound)
                                        lastEmittedEvent.store(NetworkEvent.ConnectionNotFound)
                                    } else {
                                        if (lastEmittedEvent.load()
                                                is NetworkEvent.ConnectionEstablished
                                        ) {
                                            return@launch
                                        }
                                        eventDispatcher.dispatch(NetworkEvent.ConnectionEstablished)
                                        lastEmittedEvent.store(NetworkEvent.ConnectionEstablished)
                                    }
                                }
                            }

                            override fun onLost(network: Network) {
                                if (lastEmittedEvent.load() is NetworkEvent.ConnectionLost) {
                                    return
                                }
                                eventDispatcher.dispatch(NetworkEvent.ConnectionLost)
                                lastEmittedEvent.store(NetworkEvent.ConnectionLost)
                            }
                        }

                    registerDefaultNetworkCallback(callback)
                    callback
                }
    }
}

fun Context.observeConnectivity(): Flow<Boolean> =
    callbackFlow {
        val connectivityManager =
            getSystemService(
                Context.CONNECTIVITY_SERVICE,
            ) as ConnectivityManager

        val callback =
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) {
                    val isValidated =
                        capabilities.hasCapability(
                            NetworkCapabilities.NET_CAPABILITY_VALIDATED,
                        )
                    trySend(isValidated)
                }

                override fun onLost(network: Network) {
                    trySend(false)
                }

                override fun onUnavailable() {
                    trySend(false)
                }
            }

        connectivityManager.registerDefaultNetworkCallback(callback)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
