package dev.timray.messager.services.data

interface StoreLock {
    suspend fun wait()
}
