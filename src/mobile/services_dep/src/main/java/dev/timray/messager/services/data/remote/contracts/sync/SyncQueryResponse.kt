package dev.timray.messager.services.data.remote.contracts.sync

data class SyncQueryResponse<R>(
    val created: List<R>,
    val updated: List<R>,
    val softDeleted: List<R>,
)
