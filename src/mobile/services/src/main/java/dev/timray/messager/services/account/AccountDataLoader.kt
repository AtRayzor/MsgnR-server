package dev.timray.messager.services.account

interface AccountDataLoader {
    suspend fun loadNew()

    suspend fun loadUpdated()
}
