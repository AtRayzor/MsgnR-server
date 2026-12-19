package dev.timray.messager.services.remote.data.connections

interface HubConnectionManagerFactory {
    fun create(installationId: String): HubConnectionManager

    fun createAuthorized(clientId: String): HubConnectionManager
}
