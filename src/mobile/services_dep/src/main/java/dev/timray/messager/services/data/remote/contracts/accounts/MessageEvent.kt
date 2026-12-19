package dev.timray.messager.services.data.remote.contracts.accounts

enum class AccountEmailMessageKind {
    Verification,
    PasswordReset,
}

data class MessageEvent(
    val kind: String,
    val successful: Boolean,
    val message: String?,
)
