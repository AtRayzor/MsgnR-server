package dev.timray.messager.domains.accounts

data class UserInfo(
    val displayName: String,
    val email: String,
    val resourceId: String,
    val accountStatus: AccountStatus,
    val emailStatus: EmailStatus
)