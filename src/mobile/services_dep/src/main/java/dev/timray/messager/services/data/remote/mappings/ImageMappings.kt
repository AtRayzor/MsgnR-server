package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.media.UploadImageRequestDto
import dev.timray.messager.services.data.remote.contracts.media.UploadImageRequest
import dev.timray.messager.services.data.remote.contracts.media.UploadImageRequestParams
import dev.timray.messager.services.data.remote.contracts.media.UploadImageRequestPayload

fun UploadImageRequestDto.toRequest() =
    UploadImageRequest(
        params =
            UploadImageRequestParams(
                type = type,
                id = id,
                resourceId = resourceId,
            ),
        payload =
            UploadImageRequestPayload(
                fileName = fileName,
                altText = altText,
                description = description,
                data = data,
            ),
    )
