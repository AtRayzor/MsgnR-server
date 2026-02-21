package dev.timray.messager.domains.accounts

sealed class UserInfo(
    open val email: String,
    open val resourceId: String,
    open val accountStatus: AccountStatus,
    open val emailStatus: EmailStatus
) {
    data class NotOnboarded(
        override val email: String,
        override val resourceId: String,
        override val accountStatus: AccountStatus,
        override val emailStatus: EmailStatus
    ) : UserInfo(email, resourceId, accountStatus, emailStatus)

    data class Onboarded(
        val displayName: String,
        override val email: String,
        override val resourceId: String,
        val profileId: String,
        override val accountStatus: AccountStatus,
        override val emailStatus: EmailStatus
    ) : UserInfo(email, resourceId, accountStatus, emailStatus)
}