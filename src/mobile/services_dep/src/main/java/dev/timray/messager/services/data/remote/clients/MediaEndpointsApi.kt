package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.media.UploadImageRequest
import dev.timray.messager.services.data.remote.contracts.media.UploadImageResponse
import io.ktor.client.HttpClient
import javax.inject.Inject

class MediaEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient(baseUrl, httpClient) {
        suspend fun uploadImage(request: UploadImageRequest) = post<UploadImageResponse, UploadImageRequest>("/image:upload", request)
    }
