package dev.timray.messager.data.services

import dev.timray.messager.data.contracts.conversations.ConversationQueryEndpointResponseModel
import dev.timray.messager.data.contracts.conversations.CreateConversationEndpointRequestModel
import dev.timray.messager.data.contracts.conversations.CreateConversationEndpointResponseModel
import dev.timray.messager.data.contracts.conversations.MessagesQueryEndpointResponseModel
import dev.timray.messager.data.contracts.conversations.UserConversationsEndpointResponseModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ConversationsApiService {
    @POST("conversations")
    suspend fun createConversation(
        @Header("Authorization") authorizationHeader: String,
        @Query("notify") notify: String? = null,
        @Body body: CreateConversationEndpointRequestModel
    ): CreateConversationEndpointResponseModel

    @GET("conversations/{id}")
    suspend fun queryConversation(
        @Header("Authorization") authorizationHeader: String,
        @Path("id") id: String,
        @Query("start") start: Int? = null,
        @Query("take") take: Int? = null,
    ): ConversationQueryEndpointResponseModel

    @GET("conversations/{id}/messages")
    suspend fun queryConversationMessages(
        @Header("Authorization") authorizationHeader: String,
        @Path(
            "id"
        ) conversationId: String,
        @Query("after") after: Long? = null,
        @Query("start") start: Int? = null,
        @Query("take") take: Int? = null,
    ): List<MessagesQueryEndpointResponseModel>

    @GET("conversations")
    suspend fun queryUserConversations(
        @Header("Authorization") authorizationHeader: String,
    ): List<UserConversationsEndpointResponseModel>
}