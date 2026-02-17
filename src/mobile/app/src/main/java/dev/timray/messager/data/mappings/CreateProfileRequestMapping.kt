package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.CreateProfileEndpointRequest
import dev.timray.messager.data.dtos.CreateProfileRequestDto
import java.time.format.DateTimeFormatter

fun CreateProfileRequestDto.toEndpointModel(): CreateProfileEndpointRequest {
    return CreateProfileEndpointRequest(
        givenName,
        familyName,
        displayName,
        phoneNumber,
        birthdate.format(DateTimeFormatter.ofPattern("mm/dd/yyyy"))
    )
}