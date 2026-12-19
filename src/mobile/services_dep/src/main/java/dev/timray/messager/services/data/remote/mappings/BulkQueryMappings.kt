package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.BulkQueryDto
import dev.timray.messager.services.data.remote.contracts.BulkQuery

fun BulkQueryDto.toBulkQuery() = BulkQuery(this)
