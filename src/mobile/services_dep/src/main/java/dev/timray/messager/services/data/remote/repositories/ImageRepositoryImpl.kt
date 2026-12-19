package dev.timray.messager.data.repositories

import dev.timray.messager.data.remote.dtos.media.UploadImageRequestDto
import dev.timray.messager.data.remote.dtos.media.UploadImageResponseDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.MediaEndpointsApi
import dev.timray.messager.services.data.remote.mappings.toRequest
import dev.timray.messager.services.data.remote.repositories.ImageRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryError
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import dev.timray.messager.services.data.repositories.toRepositoryResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageRepositoryImpl
    @Inject
    constructor(
        private val mediaEndpointsApi: MediaEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : ImageRepository {
        override suspend fun uploadImage(dto: UploadImageRequestDto): RepositoryResponse<UploadImageResponseDto, RepositoryError> =
            withContext(dispatcher) {
                mediaEndpointsApi.uploadImage(dto.toRequest()).toRepositoryResponse()
            }
    }
