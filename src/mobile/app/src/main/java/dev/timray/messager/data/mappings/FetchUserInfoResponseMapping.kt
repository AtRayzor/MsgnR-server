package dev.timray.messager.data.mappings

import dev.timray.messager.data.contracts.accounts.FetchUserInfoResponseModel
import dev.timray.messager.data.dtos.accounts.FetchUserInfoResponseDto
import dev.timray.messager.domains.accounts.AccountStatus
import dev.timray.messager.domains.accounts.EmailStatus

fun FetchUserInfoResponseModel.toDTOs(): FetchUserInfoResponseDto {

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