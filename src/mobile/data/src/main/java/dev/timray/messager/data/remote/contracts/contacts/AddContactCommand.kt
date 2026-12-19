@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.data.remote.contracts.contacts

import android.annotation.SuppressLint
import kotlinx.serialization.Serializable

@Serializable
data class AddContactCommandPayload(
    val targetId: String,
)

@Serializable
data class AddContactCommand(
    val payload: AddContactCommandPayload,
)
