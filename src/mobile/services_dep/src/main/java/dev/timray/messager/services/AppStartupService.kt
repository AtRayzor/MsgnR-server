package dev.timray.messager.services

import dev.timray.messager.services.connection.ConnectionMonitor
import dev.timray.messager.services.connection.ConnectionStateUpdater
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppStartupService
    @Inject
    constructor(
        private val connectionMonitor: ConnectionMonitor,
        private val connectionStateUpdater: ConnectionStateUpdater,
    ) {
        fun start() {
            connectionStateUpdater.start()
            connectionMonitor.run()
        }
    }
