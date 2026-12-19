package dev.timray.messager.data.repositories

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.data.local.db.Conversation
import dev.timray.messager.services.data.local.db.Database
import dev.timray.messager.services.data.local.dtos.LocalConversationQueryDto
import dev.timray.messager.services.data.local.dtos.LocalConversationUpdateFromRemoteDto
import dev.timray.messager.services.data.local.mappers.toDto
import dev.timray.messager.services.data.local.repositories.LocalConversationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import javax.inject.Inject

internal class LocalConversationRepositoryImpl
    @Inject
    constructor(
        accountStateProvider: AccountStateProvider,
        private val database: Database,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : LocalConversationRepository {
        private val resourceId = accountStateProvider.getAuthorizedAccountState().resourceId

        override suspend fun getLastSyncedAtTime(): Long =
            database.transactionWithResult {
                database.conversationQueries
                    .queryLastSyncAtTime()
                    .executeAsOneOrNull()
                    ?.lasySyncedAt ?: 0
            }

        override suspend fun insert(conversation: Conversation) =
            database.transaction {
                database.conversationQueries.insert(conversation)
            }

        override suspend fun bulkInsert(conversations: List<Conversation>) =
            database.transaction {
                conversations.forEach { conv ->
                    database.conversationQueries.insert(conv)
                }
            }

        override suspend fun update(dto: LocalConversationUpdateFromRemoteDto) =
            database.transaction {
                database.conversationQueries.update(dto.groupName, dto.remoteId)
            }

        override suspend fun bulkUpdate(dtos: List<LocalConversationUpdateFromRemoteDto>) =
            database.transaction {
                dtos.forEach { d ->
                    database.conversationQueries.update(d.groupName, d.remoteId)
                }
            }

        override suspend fun getUserConversations() =
            database.transactionWithResult {
                userConversationsQuery().executeAsList().map { response -> response.toDto() }
            }

        context(coroutineScope: CoroutineScope)
        override fun getUserConversationsFlow(): Flow<List<LocalConversationQueryDto>> =
            userConversationsQuery()
                .asFlow()
                .mapToList(dispatcher)
                .map { conversations -> conversations.map { c -> c.toDto() } }
                .distinctUntilChanged()
                .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                .shareIn(coroutineScope, started = SharingStarted.Lazily, replay = 1)

        private fun userConversationsQuery() = database.conversationQueries.queryByMemberByResourceId(resourceId)
    }
