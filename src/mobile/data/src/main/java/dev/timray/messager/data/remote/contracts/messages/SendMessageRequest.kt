
@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.messages

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface SendMessageRequestParams {
    val senderId: String
    val conversationId: String

    @Serializable
    @SerialName("New")
    data class New(
        val id: String,
        val idempotencyId: String,
        override val conversationId: String,
        override val senderId: String,
        val sentAt: Long,
        val parentId: String?,
    ) : SendMessageRequestParams

    @Serializable
    @SerialName("Edited")
    data class Edited(
        val id: String,
        override val conversationId: String,
        override val senderId: String,
        val editedAt: Long,
    ) : SendMessageRequestParams
}

@Serializable
data class SendMessageRequestPayload(
    val text: String,
)

@Serializable
data class SendMessageRequest(
    val params: SendMessageRequestParams,
    val payload: SendMessageRequestPayload,
)
