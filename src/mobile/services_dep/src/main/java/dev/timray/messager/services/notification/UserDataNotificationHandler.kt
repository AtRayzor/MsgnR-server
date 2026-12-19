package dev.timray.messager.services.notification

import dev.timray.messager.data.remote.dtos.notification.ResourceName
import dev.timray.messager.data.remote.dtos.notification.SingleItemNotificationRequestDto
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject
import kotlin.reflect.KClass

internal class UserDataNotificationHandler
    @Inject
    constructor(
        resourceName: ResourceName,
        messageType: KClass<SingleItemNotificationRequestDto>,
        notificationRequestSource: NotificationRequestSource,
        coroutineScope: CoroutineScope,
    ) : NotificationHandler<SingleItemNotificationRequestDto>(
            resourceName,
            messageType,
            notificationRequestSource,
            coroutineScope,
        ) {
        override suspend fun handle(request: SingleItemNotificationRequestDto) {
            TODO("Not yet implemented")
        }
    }
