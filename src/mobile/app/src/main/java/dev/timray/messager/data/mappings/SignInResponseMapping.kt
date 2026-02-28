package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.accounts.SignInEndpointResponseModel
import dev.timray.messager.data.dtos.accounts.SignInResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun SignInEndpointResponseModel.toDTOs(): SignInResponseDto {
    return SignInResponseDto(
        email,
        accessToken,
        refreshToken,
        EmailStatus.parse(emailStatus),
        AccountStatus.parse(status)
    );
}