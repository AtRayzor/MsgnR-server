package dev.timray.messager.services.account

sealed interface TokenResult {
    object None : TokenResult

    data class Found(
        val rawToken: String,
    ) : TokenResult
}
