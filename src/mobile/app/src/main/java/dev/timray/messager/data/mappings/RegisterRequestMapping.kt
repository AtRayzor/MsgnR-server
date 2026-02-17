package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.RegisterEndpointRequest
import dev.timray.messager.data.dtos.RegisterRequestDto

fun RegisterRequestDto.toEndpointModel():  RegisterEndpointRequest {
    return RegisterEndpointRequest(
        this.stage.name,
        this.email,
        this.password,
        this.repeatedPassword
    )
}