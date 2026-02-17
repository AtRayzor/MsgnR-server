package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.SignInEndpointRequest
import dev.timray.messager.data.dtos.SignInRequestDto

fun SignInRequestDto.toEndpointModel(): SignInEndpointRequest {
    return SignInEndpointRequest(
        stage.name,
        email,
        password
    )
}