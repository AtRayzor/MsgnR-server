package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.FetchUserInfoResponseModel
import dev.timray.messager.data.dtos.FetchUserInfoResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun FetchUserInfoResponseModel.toDto(): FetchUserInfoResponseDto {

    return FetchUserInfoResponseDto(
        accountId,
        resourceId,
        email,
        displayName,
        AccountStatus.parse(accountStatus),
        EmailStatus.parse(emailStatus)
    )
}