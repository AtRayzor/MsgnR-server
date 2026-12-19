package dev.timray.messager.data.local.repositories

import android.util.Log
import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import dev.timray.messager.data.local.db.Database
import dev.timray.messager.data.local.db.Message
import dev.timray.messager.data.local.db.QueryByConversationId
import dev.timray.messager.data.local.mappings.syncMetadata
import dev.timray.messager.data.local.mappings.toDTO
import dev.timray.messager.data.local.mappings.toDto
import dev.timray.messager.data.local.mappings.toEntity
import dev.timray.messager.data.local.mappings.toSyncItem
import dev.timray.messager.data.local.utils.executeCatching
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalCreateMessageCommandDto
import dev.timray.messager.services.local.data.dtos.LocalMessageQueryDto
import dev.timray.messager.services.local.data.repositories.LocalMessageRepository
import dev.timray.messager.services.remote.data.dtos.conversations.MessagesQueryResponseDto
import dev.timray.messager.utils.utils.discard
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(
    AppScope::class,
    binding = binding<LocalMessageRepository>(),
)
class LocalMessageRepositoryImpl(
    private val database: Database,
    private val idsProvider: UserIdsProvider,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LocalMessageRepository {
    override suspend fun sendMessage(dto: LocalCreateMessageCommandDto) {
        withContext(ioDispatcher) {
            executeCatching(onFail = { cause ->
                Log
                    .e(
                        "LocalMessageRepository",
                        "Failed to insert new message due to exception",
                        cause,
                    ).discard()
            }) {
                dto
                    .toEntity()
                    .also { entity ->
                        database.messageQueries.upsert(entity)
                        database.syncOutboxQueries.insert(entity.toSyncItem())
                    }
            }
        }
    }

    override suspend fun insertFromRemote(dtos: List<MessagesQueryResponseDto>) =
        withContext(ioDispatcher) {
            executeCatching(onFail = { cause ->
                Log
                    .e(
                        "LocalMessageRepository",
                        "Failed to insert remote records due to an exception",
                        cause,
                    ).discard()
            }) {
                val resourceId = idsProvider.getResourceId()

                dtos
                    .map { dto -> dto.toEntity(resourceId) }
                    .let { entities ->
                        database.transaction {
                            database.syncMetadataQueries.insert(
                                syncMetadata(SyncEntityType.MESSAGE),
                            )

                            entities.forEach { entity ->
                                database.messageQueries.upsert(entity)
                                database.messageQueries.updateLastSyncedAt(entity.id)
                            }
                        }
                    }
            }
        }

    override suspend fun insertFromRemote(dto: MessagesQueryResponseDto) =
        insertFromRemote(listOf(dto))

    override suspend fun queryChatMessages(conversationId: String): List<LocalMessageQueryDto> =
        withContext(ioDispatcher) {
            createMessageQuery(conversationId).runQuery()
        }

    override fun queryChatMessagesAsFlow(
        conversationId: String,
    ): Flow<List<LocalMessageQueryDto>> =
        createMessageQuery(conversationId)
            .asFlow()
            .transform { query -> emit(query.runQuery()) }
            .flowOn(ioDispatcher)
            .distinctUntilChanged()
            .catch { cause ->
                Log
                    .e(
                        "LocalMessageRepository",
                        "An exception occurred while querying the messages for the chat " +
                            "with id '$conversationId'.",
                        cause,
                    ).discard()
            }

    private fun createMessageQuery(conversationId: String) =
        database.messageQueries.queryByConversationId(conversationId)

    private suspend fun Query<QueryByConversationId>.runQuery() =
        database.transactionWithResult {
            this@runQuery
                .executeAsList()
                .map { entity ->
                    entity
                        .toDto()
                        .let { dto ->
                            dto.copy(
                                commentIds =
                                    createChildrenQuery(
                                        entity.id,
                                    ).executeAsList(),
                                photos =
                                    createImagesQuery(
                                        entity.id,
                                    ).executeAsList().map { img ->
                                        img.toDTO()
                                    },
                                reactions =
                                    createReactionsQuery(
                                        dto.id,
                                    ).executeAsList().map { react ->
                                        react.toDTO()
                                    },
                            )
                        }
                }
        }

    private fun createImagesQuery(messageId: String) =
        database.messageQueries.queryImages(messageId)

    private fun createReactionsQuery(messageId: String) =
        database.messageQueries.queryReactions(messageId)

    private fun createChildrenQuery(messageId: String) =
        database.messageQueries.queryCommentIds(messageId)
}
