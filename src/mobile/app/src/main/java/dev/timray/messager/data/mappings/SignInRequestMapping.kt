package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.accounts.SignInEndpointRequest
import dev.timray.messager.data.dtos.accounts.SignInRequestDto

fun SignInRequestDto.toEndpointModel(): SignInEndpointRequest {
    return SignInEndpointRequest(
        stage.name,
        email,
        password
    )
}