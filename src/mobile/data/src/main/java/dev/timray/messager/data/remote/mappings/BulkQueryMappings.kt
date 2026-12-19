package dev.timray.messager.data.remote.mappings

import dev.timray.messager.data.remote.contracts.BulkQuery
import dev.timray.messager.data.remote.contracts.BulkQueryParams
import dev.timray.messager.services.remote.data.dtos.BulkQueryDto

fun BulkQueryDto.toQuery(): BulkQuery =
    when (this) {
        is BulkQueryDto.ByDelta -> {
            BulkQueryParams.ByDelta(
                afterTime = afterTime,
            )
        }

        is BulkQueryDto.ByResourceIds -> {
            BulkQueryParams.ByResourceIds(
                resourceIds = resourceIds,
            )
        }
    }.let { params ->
        BulkQuery(params = params)
    }
