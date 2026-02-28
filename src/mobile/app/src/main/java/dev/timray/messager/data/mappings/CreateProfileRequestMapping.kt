package dev.timray.messager.data.mappings

import dev.timray.messager.utils.dateFormatter
import dev.timray.messager.data.contracts.accounts.CreateProfileEndpointRequest
import dev.timray.messager.data.dtos.accounts.CreateProfileRequestDto
import kotlinx.datetime.format

fun CreateProfileRequestDto.toEndpointModel(): CreateProfileEndpointRequest {
    return CreateProfileEndpointRequest(
        givenName,
        familyName,
        displayName,
        phoneNumber,
        birthdate.format(dateFormatter)
    )
}