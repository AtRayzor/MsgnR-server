package dev.timray.messager.services.data.remote.contracts.sync

data class SyncQueryParams(
    val afterTime: Long,
)

data class SyncQuery(
    val params: SyncQueryParams,
)
