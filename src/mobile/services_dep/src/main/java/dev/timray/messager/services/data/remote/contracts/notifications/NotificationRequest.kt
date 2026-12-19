package dev.timray.messager.services.data.remote.contracts.notifications

sealed interface NotificationRequest {
    val resourceName: String
}

data class SingleItemNotificationRequest(
    override val resourceName: String,
    val resourceId: String,
) : NotificationRequest

data class MultipleItemNotificationRequest(
    override val resourceName: String,
    val resourceIds: List<String>,
) : NotificationRequest

data class NotificationRequestModel(
    val resourceName: String,
    val resourceId: String? = null,
    val resourceIds: List<String>? = null,
)

fun NotificationRequestModel.getRequest(): NotificationRequest =
    when {
        resourceId != null && resourceIds == null -> {
            SingleItemNotificationRequest(resourceName, resourceId)
        }

        resourceId == null && resourceIds != null -> {
            MultipleItemNotificationRequest(resourceName, resourceIds)
        }

        else -> {
            error("Invalid notification message.")
        }
    }
