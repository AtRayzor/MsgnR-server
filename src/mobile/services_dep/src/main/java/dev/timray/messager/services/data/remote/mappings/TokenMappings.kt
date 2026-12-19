package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.accounts.RefreshTokensRequestDto
import dev.timray.messager.services.data.remote.contracts.accounts.RefreshTokensRequest

fun RefreshTokensRequestDto.toRequest() = RefreshTokensRequest(this)
