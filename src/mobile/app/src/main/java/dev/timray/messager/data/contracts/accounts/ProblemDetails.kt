package dev.timray.messager.data.contracts.accounts

import kotlinx.serialization.Serializable

@Serializable
data class ProblemDetails(
    val type: String?,
    val title: String?,
    val status: Int?,
    val detail: String?,
    val instance: String?,
    val fieldErrors: Map<String, String>?,
    val tags: Map<String, String>
)
