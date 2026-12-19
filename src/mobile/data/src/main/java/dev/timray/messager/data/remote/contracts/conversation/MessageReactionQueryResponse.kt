package dev.timray.messager.data.remote.contracts.conversation

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class MessageReactionQueryResponse(
    val messageId: String,
    val reactorId: String,
    val symbol: String,
)
