package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.SignInEndpointResponseModel
import dev.timray.messager.data.dtos.SignInResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun SignInEndpointResponseModel.toDto(): SignInResponseDto {
    return SignInResponseDto(
        email,
        accessToken,
        refreshToken,
        EmailStatus.parse(emailStatus),
        AccountStatus.parse(status)
    );
}