package dev.timray.messager.services.remote.network.notification

import android.util.Log
import dev.timray.messager.services.local.data.repositories.LocalMessageRepository
import dev.timray.messager.services.remote.data.dtos.bulkQueryDto
import dev.timray.messager.services.remote.data.dtos.notification.ResourceName
import dev.timray.messager.services.remote.data.dtos.notification.SingleItemNotificationDto
import dev.timray.messager.services.remote.data.repositories.RemoteConversationRepository
import dev.timray.messager.services.remote.data.repositories.RepositoryResponse

class MessageNotificationHandler(
    private val remoteRepository: RemoteConversationRepository,
    private val localRepository: LocalMessageRepository,
) : ResourceNotificationHandler<SingleItemNotificationDto>(
        ResourceName.MESSAGE,
    ) {
    override suspend fun handle(request: SingleItemNotificationDto) {
        when (val response = remoteRepository.bulkQueryMessages(bulkQueryDto(request.resourceId))) {
            is RepositoryResponse.Error -> {
                Log.d(
                    "MessageNotificationHandler",
                    "Failed to retrieve new messages from remote repository",
                )
            }

            is RepositoryResponse.Success -> {
                localRepository.insertFromRemote(response.data)
            }
        }
    }
}

class ConversationNotificationHandler(
    private val remoteRepository: RemoteConversationRepository,
    private val localRepository: LocalMessageRepository,
) : ResourceNotificationHandler<SingleItemNotificationDto>(
        ResourceName.CONVERSATION,
    ) {
    override suspend fun handle(request: SingleItemNotificationDto) {
        when (val response = remoteRepository.bulkQueryMessages(bulkQueryDto(request.resourceId))) {
            is RepositoryResponse.Error -> {
                Log.d(
                    "ConversationNotificationHandler",
                    "Failed to retrieve new conversation from remote repository",
                )
            }

            is RepositoryResponse.Success -> {
                localRepository.insertFromRemote(response.data)
            }
        }
    }
}
