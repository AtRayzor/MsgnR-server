package dev.timray.messager.data.contracts.accounts

enum class AccountEmailMessageKind {
    Verification,
    PasswordReset
}

data class MessageEvent(val kind: String, val successful: Boolean, val message: String?)
