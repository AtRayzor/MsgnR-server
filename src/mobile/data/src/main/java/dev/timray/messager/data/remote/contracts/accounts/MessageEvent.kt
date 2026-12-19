package dev.timray.messager.services.data.remote.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
enum class AccountEmailMessageKind {
    Verification,
    PasswordReset,
}

@Serializable
data class MessageEvent(
    val kind: String,
    val successful: Boolean,
    val message: String?,
)
