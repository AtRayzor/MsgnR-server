package dev.timray.messager.data.repositories

import app.cash.sqldelight.coroutines.asFlow
import dev.timray.messager.data.remote.dtos.messages.MessageQueryResponseDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.local.db.Database
import dev.timray.messager.services.data.local.db.Message
import dev.timray.messager.services.data.local.dtos.LocalMessageQueryDto
import dev.timray.messager.services.data.local.dtos.LocalUpdateMessageFromRemoteDto
import dev.timray.messager.services.data.local.mappers.createMessageDto
import dev.timray.messager.services.data.local.mappers.toEntity
import dev.timray.messager.services.data.repositories.LocalMessagesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class LocalMessagesRepositoryImpl
    @Inject
    constructor(
        private val database: Database,
        @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    ) : LocalMessagesRepository {
        override suspend fun getLatestMessageTime(): Long =
            withContext(ioDispatcher) {
                database.transactionWithResult {
                    database.messageQueries.queryLastSyncedAt().executeAsOneOrNull() ?: 0
                }
            }

        override suspend fun insert(message: MessageQueryResponseDto) =
            withContext(ioDispatcher) {
                database.transaction {
                    database.messageQueries.insertLocal(message.toEntity())
                }
            }

        override suspend fun bulkInsert(messages: List<Message>) =
            withContext(ioDispatcher) {
                database.transaction {
                    messages.forEach { msg ->
                        database.messageQueries.insertLocal(msg)
                    }
                }
            }

        override suspend fun update(dto: LocalUpdateMessageFromRemoteDto) =
            withContext(ioDispatcher) {
                database.transaction {
                    database.messageQueries.updateFromRemote(
                        remotId = dto.remoteId,
                        editedAt = dto.editedAt,
                        text = dto.text,
                    )
                }
            }

        override suspend fun bulkUpdate(dtos: List<LocalUpdateMessageFromRemoteDto>) =
            withContext(ioDispatcher) {
                database.transaction {
                    dtos.forEach { dto ->
                        database.messageQueries.updateFromRemote(
                            remotId = dto.remoteId,
                            editedAt = dto.editedAt,
                            text = dto.text,
                        )
                    }
                }
            }

        override suspend fun queryMessages(
            conversationId: String,
            after: Long,
        ): List<LocalMessageQueryDto> =
            withContext(ioDispatcher) {
                database.transactionWithResult {
                    getMessagesQuery(conversationId, after)
                        .executeAsList()
                        .map { msg ->
                            val reactions = database.messageQueries.queryReactions(msg.id).executeAsList()
                            val images = database.messageQueries.queryImages(msg.id).executeAsList()
                            val commentIds = database.messageQueries.queryCommentIds(msg.id).executeAsList()

                            createMessageDto(msg, reactions, images, commentIds)
                        }
                }
            }

        @OptIn(ExperimentalCoroutinesApi::class)
        context(coroutineScope: CoroutineScope)
        override suspend fun queryMessagesAsFlow(
            conversationId: String,
            after: Long,
        ): Flow<List<LocalMessageQueryDto>> =
            database
                .transactionWithResult {
                    getMessagesQuery(conversationId, after)
                }.asFlow()
                .mapLatest { query ->
                    database.transactionWithResult {
                        query
                            .executeAsList()
                            .map { msg ->
                                val reactions = database.messageQueries.queryReactions(msg.id).executeAsList()
                                val images = database.messageQueries.queryImages(msg.id).executeAsList()
                                val commentIds = database.messageQueries.queryCommentIds(msg.id).executeAsList()

                                createMessageDto(msg, reactions, images, commentIds)
                            }
                    }
                }.distinctUntilChanged()
                .buffer(capacity = 1)
                .shareIn(coroutineScope, started = SharingStarted.Lazily, replay = 1)

        private fun getMessagesQuery(
            conversationId: String,
            after: Long,
        ) = database.messageQueries
            .queryByConversationId(conversationId)
    }
