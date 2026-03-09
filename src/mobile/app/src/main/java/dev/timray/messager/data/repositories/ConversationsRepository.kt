package dev.timray.messager.data.repositories

import com.google.gson.Gson
import dev.timray.messager.data.dtos.conversations.CreateConversationRequestDto
import dev.timray.messager.data.mappings.toDTOs
import dev.timray.messager.data.services.ConversationsApiService
import dev.timray.messager.services.UserManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConversationsRepository @Inject constructor(
    gson: Gson,
    val conversationsApiService: ConversationsApiService,
    val userManager: UserManager
) : DataRepository(gson) {
    val authHeaderValue
        get() = if (userManager.accessToken != null) "Bearer ${userManager.accessToken}" else error(
            "Only authorized users may access the data in this repository"
        )

    suspend fun fetchUserConversations() =
        send {
            val model = conversationsApiService.queryUserConversations(authHeaderValue)
            RepositoryResponse.Success(model)
        }

    suspend fun createConversation(dto: CreateConversationRequestDto) = send {
        val response = conversationsApiService.createConversation(
            authorizationHeader = userManager.getBearerHeaderValue(),
            notify = "t",
            body = dto
        )
        RepositoryResponse.Success(response)
    }

    suspend fun fetchConversationMessages(id: String, after: Long = 0) = send {
        val messages =
            conversationsApiService.queryConversationMessages(
                authorizationHeader = userManager.getBearerHeaderValue(),
                conversationId = id,
                after = after,
            )
        RepositoryResponse.Success(messages)
    }

    suspend fun fetchConversation(id: String) = send {
        val conversation =
            conversationsApiService.queryConversation(
                authorizationHeader = userManager.getBearerHeaderValue(),
                id = id
            )
        RepositoryResponse.Success(conversation)
    }

}