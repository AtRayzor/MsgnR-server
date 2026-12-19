package dev.timray.messager.services.data.remote.contracts

data class BulkQueryParams(
    override val afterTime: Long,
) : BulkQueryParamsBase

data class BulkQuery(
    override val params: BulkQueryParams,
) : BulkQueryBase
