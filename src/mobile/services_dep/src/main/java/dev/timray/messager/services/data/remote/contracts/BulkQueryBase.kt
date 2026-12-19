package dev.timray.messager.services.data.remote.contracts

interface BulkQueryParamsBase {
    val afterTime: Long
}

interface BulkQueryBase {
    val params: BulkQueryParamsBase
}
