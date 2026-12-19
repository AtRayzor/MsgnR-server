package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.accounts.RegistrationRequestDto
import dev.timray.messager.data.remote.dtos.accounts.SignInRequestDto
import dev.timray.messager.services.data.remote.contracts.accounts.RegistrationRequest
import dev.timray.messager.services.data.remote.contracts.accounts.SignInRequest

fun RegistrationRequestDto.toRequest() = RegistrationRequest(this)

fun SignInRequestDto.toRequest() = SignInRequest(this)
