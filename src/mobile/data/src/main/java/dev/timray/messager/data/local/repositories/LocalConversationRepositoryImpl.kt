package dev.timray.messager.data.local.repositories

import android.util.Log
import app.cash.sqldelight.coroutines.asFlow
import dev.timray.messager.data.local.db.Database
import dev.timray.messager.data.local.db.MemberJunction
import dev.timray.messager.data.local.mappings.createSyncOutboxItem
import dev.timray.messager.data.local.mappings.mapToEntity
import dev.timray.messager.data.local.mappings.syncMetadata
import dev.timray.messager.data.local.mappings.toActiveConversationMember
import dev.timray.messager.data.local.mappings.toConversationMember
import dev.timray.messager.data.local.mappings.toDTO
import dev.timray.messager.data.local.mappings.toEntity
import dev.timray.messager.data.local.utils.executeCatching
import dev.timray.messager.data.remote.mappings.getMemberEntities
import dev.timray.messager.data.remote.mappings.toEntity
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.local.LocalUserIdProvider
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalActiveConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalConversationQueryDto
import dev.timray.messager.services.local.data.dtos.LocalConversationUpdateFromRemoteDto
import dev.timray.messager.services.local.data.dtos.LocalCreateConversationDto
import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.remote.data.dtos.conversations.ConversationQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.conversations.GroupMemberQueryResponseDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.withContext

@Inject
@ContributesBinding(AppScope::class, binding = binding<LocalConversationRepository>())
class LocalConversationRepositoryImpl(
    private val database: Database,
    val idsProvider: UserIdsProvider,
    val localIdsProvider: LocalUserIdProvider,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : LocalConversationRepository {
    private val resourceId: String
        get() = idsProvider.getResourceId()

    private val userId: String
        get() = localIdsProvider.userId

    override fun queryAsFlow(id: String): Flow<LocalActiveConversationQueryDto> =
        database
            .conversationQueries
            .queryConversation(id)
            .asFlow()
            .transform { query ->
                database.transactionWithResult<LocalActiveConversationQueryDto?> {
                    query
                        .executeAsOneOrNull()
                        ?.let { entity ->
                            createMemberQuery(entity.id)
                                .executeAsList()
                                .let { members ->
                                    entity
                                        .toDTO()
                                        .let { dto ->
                                            dto.copy(
                                                group =
                                                    dto.group.copy(
                                                        members =
                                                            members.map { mem ->
                                                                mem.toActiveConversationMember()
                                                            } +
                                                                createUserMemberQuery(
                                                                    entity.id,
                                                                ).executeAsOne()
                                                                    .toActiveConversationMember(),
                                                    ),
                                            )
                                        }
                                }
                        }.also { dto -> emit(dto) }
                }
            }.filterNotNull()
            .distinctUntilChanged()
            .catch { cause ->
                Log.e(
                    "LocalConversationRepository",
                    "An exception occurred while listening for updates to the user's chat's.",
                    cause,
                )
            }.flowOn(ioDispatcher)

    override suspend fun insertNew(dto: LocalCreateConversationDto) {
        withContext(ioDispatcher) {
            try {
                database.transaction {
                    dto
                        .toEntity()
                        .let { entity ->
                            database.conversationQueries.upsert(entity)
                            database.conversationQueries.insertMember(
                                MemberJunction(
                                    conversationId = entity.id,
                                    userMemberId = resourceId,
                                    memberId = null,
                                ),
                            )

                            dto.otherMemberIds.forEach { memberId ->
                                database.conversationQueries.insertMember(
                                    MemberJunction(
                                        conversationId = entity.id,
                                        memberId = memberId,
                                        userMemberId = null,
                                    ),
                                )
                            }

                            database.syncOutboxQueries.insert(
                                dto.createSyncOutboxItem(entity.sharedId),
                            )
                        }
                }
            } catch (tr: Throwable) {
                if (tr is CancellationException) {
                    ensureActive()
                }

                Log.e(
                    "LocalConversationRepository",
                    "An error occurred while attempting to create a chat session.",
                    tr,
                )
            }
        }
    }

    override suspend fun insertFromRemote(dto: ConversationQueryResponseDto) =
        insertFromRemote(listOf(dto))

    override suspend fun insertGroupMembersFromRemote(dtos: List<GroupMemberQueryResponseDto>) =
        withContext(ioDispatcher) {
            executeCatching(onFail = { cause ->
                Log.e(
                    "LocalConversationRepository",
                    "An error occurred while trying to insert chat members.",
                    cause,
                )
            }) {
                database.transaction {
                    dtos.forEach { dto ->
                        database.relatedUserQueries.upsert(dto.mapToEntity(userId))
                    }
                }
            }
        }

    override suspend fun insertFromRemote(dtos: List<ConversationQueryResponseDto>) =
        withContext(ioDispatcher) {
            executeCatching(onFail = { cause ->
                Log.e(
                    "LocalConversationRepository",
                    "An exception occurred while listening for updates to the user's chat's.",
                    cause,
                )
            }) {
                database.transaction {
                    database.syncMetadataQueries.insert(
                        syncMetadata(SyncEntityType.CHAT),
                    )

                    dtos
                        .forEach { dto ->
                            val entity = dto.toEntity()
                            val members = dto.getMemberEntities(resourceId)

                            database.conversationQueries.upsert(entity)
                            members.forEach { memberEntity ->
                                database.conversationQueries.insertMember(memberEntity)
                            }
                        }
                }
            }
        }

    override suspend fun updateConversation(dtos: LocalConversationUpdateFromRemoteDto) {
        withContext(ioDispatcher) {
            TODO("Not yet implemented")
        }
    }

    override suspend fun queryRecentConversations(): List<LocalConversationQueryDto> =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                createQuery()
                    .executeAsList()
                    .map { entity ->
                        createMemberQuery(entity.id)
                            .executeAsList()
                            .let { members ->
                                entity.toDTO().copy(
                                    members =
                                        members.map { mem ->
                                            mem.toConversationMember()
                                        },
                                )
                            }
                    }
            }
        }

    override fun queryRecentConversationsAsFlow(): Flow<List<LocalConversationQueryDto>> =
        createQuery()
            .asFlow()
            .transform { results ->
                database.transactionWithResult {
                    results
                        .executeAsList()
                        .map { entity ->
                            createMemberQuery(entity.id)
                                .executeAsList()
                                .let { members ->
                                    entity.toDTO().copy(
                                        members =
                                            members.map { mem ->
                                                mem.toConversationMember()
                                            } +
                                                createUserMemberQuery(
                                                    entity.id,
                                                ).executeAsOne().toConversationMember(),
                                    )
                                }
                        }.also { dto -> emit(dto) }
                }
            }.flowOn(ioDispatcher)
            .distinctUntilChanged()
            .catch { cause ->
                Log.e(
                    "LocalConversationRepository",
                    "An exception occurred while listening for updates to the user's " +
                        "recent chat's.",
                    cause,
                )
            }

    private fun createQuery(maxCount: Long = 30) =
        database.conversationQueries.queryConversationByUserId(userId)

    private fun createUserMemberQuery(conversationId: String) =
        database.conversationQueries.queryUserMember(conversationId)

    private fun createMemberQuery(conversationId: String) =
        database.conversationQueries.queryRelatedMembers(conversationId)
}
