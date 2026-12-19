package dev.timray.messager.services.data.connections

interface HubConnectionManagerFactory {
    fun getOrCreate(installationId: String): HubConnectionManager
}
