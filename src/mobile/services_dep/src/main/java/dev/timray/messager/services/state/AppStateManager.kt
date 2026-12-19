package dev.timray.messager.services.state

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.connection.ConnectionMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppStateManager
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val appStateStore: AppStateStore,
        private val appConnectionMonitor: ConnectionMonitor,
    ) {
        fun run() {
            coroutineScope.launch {
            }
        }

        private suspend fun initialize() =
            coroutineScope {
            }
    }
