package dev.timray.messager.data.mappings

import dev.timray.messager.core.time.dateFormatter
import dev.timray.messager.data.contracts.CreateProfileEndpointRequest
import dev.timray.messager.data.dtos.CreateProfileRequestDto
import kotlinx.datetime.format
import java.time.format.DateTimeFormatter

fun CreateProfileRequestDto.toEndpointModel(): CreateProfileEndpointRequest {
    return CreateProfileEndpointRequest(
        givenName,
        familyName,
        displayName,
        phoneNumber,
        birthdate.format(dateFormatter)
    )
}