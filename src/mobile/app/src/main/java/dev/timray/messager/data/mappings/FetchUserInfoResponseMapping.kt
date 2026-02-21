package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.FetchUserInfoResponseModel
import dev.timray.messager.data.dtos.FetchUserInfoResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun FetchUserInfoResponseModel.toDto(): FetchUserInfoResponseDto {

    return FetchUserInfoResponseDto(
        accountId = accountId,
        resourceId = resourceId,
        profileId = profileId,
        email = email,
        displayName = displayName,
        accountStatus = AccountStatus.parse(accountStatus),
        emailStatus = EmailStatus.parse(emailStatus)
    )
}