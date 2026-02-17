package dev.timray.messager.data.contracts

data class FetchUserInfoResponseModel(
    val accountId: String,
    val resourceId: String,
    val email: String,
    val displayName: String,
    val accountStatus: String,
    val emailStatus: String
)
