package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class SendEmailVerificationMessageRequestModel(val email: String)
