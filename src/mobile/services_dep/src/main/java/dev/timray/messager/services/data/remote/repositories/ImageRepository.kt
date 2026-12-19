package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.media.UploadImageRequestDto
import dev.timray.messager.data.remote.dtos.media.UploadImageResponseDto

sealed class ImageUploadType(
    val query: String,
) {
    object UserAvatar : ImageUploadType("ua")

    object GroupDisplay : ImageUploadType("gd")

    object MessageContent : ImageUploadType("mc")
}

interface ImageRepository {
    suspend fun uploadImage(dto: UploadImageRequestDto): RepositoryResponse<UploadImageResponseDto, RepositoryError>
}
