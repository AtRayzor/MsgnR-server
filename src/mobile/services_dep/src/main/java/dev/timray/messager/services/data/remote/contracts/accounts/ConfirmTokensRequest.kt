package dev.timray.messager.services.data.remote.contracts.accounts

data class ConfirmTokensRequestParams(
    val kind: String,
    val code: String,
    val email: String,
)

data class ConfirmTokensRequest(
    val params: ConfirmTokensRequestParams,
)
