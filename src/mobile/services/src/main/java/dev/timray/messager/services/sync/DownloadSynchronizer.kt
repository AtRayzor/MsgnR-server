package dev.timray.messager.services.sync

interface DownloadSynchronizer {
    val order: Int
        get() = 0

    suspend fun execute()
}
