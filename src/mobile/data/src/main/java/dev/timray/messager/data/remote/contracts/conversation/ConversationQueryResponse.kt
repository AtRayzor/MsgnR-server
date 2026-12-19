package dev.timray.messager.data.remote.contracts.conversation

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@SuppressLint("UnsafeOptInUsageError")
@Serializable
data class ConversationQueryResponse(
    val id: String,
    val groupId: String,
    val ownerId: String,
    val groupName: String?,
    val fallbackColor: String,
    val groupMemberIds: List<String>,
    val messageCount: Int,
)
