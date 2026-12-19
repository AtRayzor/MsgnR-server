package dev.timray.messager.services.connection

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.utils.newCoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConnectionMonitor
    @Inject
    constructor(
        @AppCoroutineScope coroutineScope: CoroutineScope,
        @IOCoroutineDispatcher dispatcher: CoroutineDispatcher,
        private val networkEventDispatcher: NetworkEventDispatcher,
    ) {
        private val connectionMonitorScope = coroutineScope.newCoroutineScope(dispatcher)

        fun run() {
            object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    if (!networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        connectionMonitorScope.launch { networkEventDispatcher.dispatch(NetworkEvent.ConnectionNotFound) }
                    }

                    connectionMonitorScope.launch { networkEventDispatcher.dispatch(NetworkEvent.ConnectionEstablished) }
                }

                override fun onLost(network: Network) {
                    connectionMonitorScope.launch { networkEventDispatcher.dispatch(NetworkEvent.ConnectionLost) }
                }
            }
        }
    }
