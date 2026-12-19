@file:SuppressLint("UnsafeOptInUsageError")

package dev.timray.messager.services.data.remote.contracts.notifications

import android.annotation.SuppressLint
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("NotificationBody")
sealed interface NotificationRequest {
    val notificationId: String
}

@Serializable
enum class TokenKind {
    @SerialName("AccountVerification")
    ACCOUNT_VERIFICATION,

    @SerialName("PasswordReset")
    PASSWORD_RESET,
}

@Serializable
sealed interface TokenVerificationNotificationPayload {
    @Serializable
    @SerialName("Success")
    data class Success(
        val accessToken: String,
    ) : TokenVerificationNotificationPayload

    @Serializable
    @SerialName("Failure")
    object Failure : TokenVerificationNotificationPayload
}

@Serializable
@SerialName("TokenVerificationNotificationBody")
data class TokenVerificationNotificationRequest(
    override val notificationId: String,
    val kind: TokenKind,
    val payload: TokenVerificationNotificationPayload,
) : NotificationRequest

@Serializable
enum class NotificationAccountStatus {
    @SerialName("New")
    NEW,

    @SerialName("Updated")
    UPDATED,
}

@Serializable
@SerialName("AccountNotificationBody")
data class AccountNotificationRequest(
    override val notificationId: String,
    val status: NotificationAccountStatus,
) : NotificationRequest

interface ResourceNotificationRequest {
    val resourceName: String
}

@Serializable
enum class ResourceAction {
    @SerialName("Create")
    CREATE,

    @SerialName("Update")
    UPDATE,

    @SerialName("SoftDelete")
    SOFT_DELETE,

    @SerialName("None")
    NONE,
}

@Serializable
@SerialName("SingleItemNotificationBody")
data class SingleItemNotificationRequest(
    override val notificationId: String,
    override val resourceName: String,
    val resourceId: String,
    val action: ResourceAction,
) : NotificationRequest,
    ResourceNotificationRequest

@Serializable
@SerialName("MultipleItemNotificationBody")
data class MultipleItemNotificationRequest(
    override val notificationId: String,
    override val resourceName: String,
    val resourceIds: List<String>,
) : NotificationRequest,
    ResourceNotificationRequest
