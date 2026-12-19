package dev.timray.messager.services.remote.data.dtos.accounts

enum class DtoUpdatedEmailStatus {
    VERIFIED,

    MODIFIED,
}

data class UpdateEmailVerificationStatusDto(
    val email: String,
    val staus: DtoUpdatedEmailStatus,
    val accessToken: String,
)
