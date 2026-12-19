package dev.timray.messager.services.notification

import dev.timray.messager.data.remote.dtos.messages.MessageQueryDto
import dev.timray.messager.data.remote.dtos.messages.MessageQueryResponseDto
import dev.timray.messager.data.remote.dtos.notification.ResourceName
import dev.timray.messager.data.remote.dtos.notification.SingleItemNotificationRequestDto
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.data.remote.repositories.RemoteMessagesRepository
import dev.timray.messager.services.data.remote.repositories.RepositoryResponse
import dev.timray.messager.services.data.repositories.LocalMessagesRepository
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageNotificationHandler
    @Inject
    constructor(
        @AppCoroutineScope coroutineScope: CoroutineScope,
        notificationRequestSource: NotificationRequestSource,
        private val remoteRepository: RemoteMessagesRepository,
        private val localRepository: LocalMessagesRepository,
    ) : NotificationHandler<SingleItemNotificationRequestDto>(
            resourceName = ResourceName.MESSAGE,
            messageType = SingleItemNotificationRequestDto::class,
            notificationRequestSource = notificationRequestSource,
            coroutineScope = coroutineScope,
        ) {
        override suspend fun handle(request: SingleItemNotificationRequestDto) {
            when (val response = remoteRepository.queryMessage(MessageQueryDto(request.resourceId))) {
                is RepositoryResponse.Error<*, *> -> { }

                is RepositoryResponse.Success<MessageQueryResponseDto, *> -> {
                    storeNewMessage(response.data)
                }
            }
        }

        private suspend fun storeNewMessage(message: MessageQueryResponseDto) {
            localRepository.insert(message)
        }
    }
