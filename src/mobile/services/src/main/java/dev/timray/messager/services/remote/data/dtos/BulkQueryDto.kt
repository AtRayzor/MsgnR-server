package dev.timray.messager.services.remote.data.dtos

sealed interface BulkQueryDto {
    data class ByDelta(
        val afterTime: Long,
    ) : BulkQueryDto

    data class ByResourceIds(
        val resourceIds: List<String>,
    ) : BulkQueryDto
}

fun bulkQueryDto(resourceId: String): BulkQueryDto = bulkQueryDto(listOf(resourceId))

fun bulkQueryDto(resourceIds: List<String>): BulkQueryDto = BulkQueryDto.ByResourceIds(resourceIds)

fun bulkQueryDto(afterTime: Long): BulkQueryDto = BulkQueryDto.ByDelta(afterTime)
