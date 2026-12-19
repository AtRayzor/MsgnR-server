@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.conversation

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class CreateConversationCommandParams(
    val notify: Boolean = true,
    val sharedId: String,
)

@Serializable
data class CreateConversationCommandPayload(
    val ownerId: String,
    val conversationId: String,
    val groupId: String,
    val resourceCreatedAt: Long,
    val initialMemberIds: List<String>,
    val groupName: String?,
)

@Serializable
data class CreateConversationCommand(
    val params: CreateConversationCommandParams,
    val payload: CreateConversationCommandPayload,
)
