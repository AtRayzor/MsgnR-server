package dev.timray.messager.data.contracts

import kotlinx.serialization.Serializable

@Serializable
data class SendEmailVerificationMessageRequestModel(val email: String)
