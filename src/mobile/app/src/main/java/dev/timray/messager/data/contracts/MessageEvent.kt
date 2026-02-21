package dev.timray.messager.data.contracts

enum class AccountEmailMessageKind {
    Verification,
    PasswordReset
}

data class MessageEvent(val kind: String, val successful: Boolean, val message: String?)
