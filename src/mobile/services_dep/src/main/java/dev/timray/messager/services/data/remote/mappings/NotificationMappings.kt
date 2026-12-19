package dev.timray.messager.services.data.remote.mappings

import dev.timray.messager.data.remote.dtos.notification.MultipleItemNotificationRequestDto
import dev.timray.messager.data.remote.dtos.notification.ResourceName
import dev.timray.messager.data.remote.dtos.notification.SingleItemNotificationRequestDto
import dev.timray.messager.services.data.remote.contracts.notifications.MultipleItemNotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.SingleItemNotificationRequest

fun NotificationRequest.toDTO() =
    when (this) {
        is MultipleItemNotificationRequest -> {
            MultipleItemNotificationRequestDto(
                resourceName =
                    ResourceName.parse(resourceName)
                        ?: error("The resource $resourceName is not supported"),
                resourceIds = resourceIds,
            )
        }

        is SingleItemNotificationRequest -> {
            SingleItemNotificationRequestDto(
                resourceName =
                    ResourceName.parse(resourceName)
                        ?: error("The resource $resourceName is not supported"),
                resourceId = resourceId,
            )
        }
    }
