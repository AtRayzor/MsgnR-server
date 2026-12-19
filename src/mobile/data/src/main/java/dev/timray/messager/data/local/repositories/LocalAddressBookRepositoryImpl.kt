package dev.timray.messager.data.local.repositories

import android.util.Log
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneNotNull
import dev.timray.messager.data.local.db.Database
import dev.timray.messager.data.local.mappings.toDTO
import dev.timray.messager.data.local.mappings.toEntity
import dev.timray.messager.data.local.mappings.toSyncItem
import dev.timray.messager.data.local.utils.executeCatching
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.local.LocalUserIdProvider
import dev.timray.messager.services.local.data.SyncEntityType
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import dev.timray.messager.services.local.data.repositories.LocalAddressBookRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.withContext
import kotlin.time.Clock

@Inject
@ContributesBinding(AppScope::class)
class LocalAddressBookRepositoryImpl(
    private val database: Database,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val localIdProvider: LocalUserIdProvider,
    private val idsProvider: UserIdsProvider,
) : LocalAddressBookRepository {
    private val resourceId: String
        get() = idsProvider.getResourceId()
    private val userId: String
        get() = localIdProvider.userId

    override suspend fun addContact(dto: LocalCreateContactDto) {
        withContext(ioDispatcher) {
            database.transaction {
                dto
                    .toEntity(localIdProvider.userId)
                    .let { entity ->
                        database.relatedUserQueries.upsert(entity)
                        database.syncOutboxQueries.insert(entity.toSyncItem())
                    }
            }
        }
    }

    override suspend fun addContactsFromRemote(dtos: List<LocalCreateContactDto>) =
        withContext(ioDispatcher) {
            executeCatching(onFail = { cause ->
                Log.e(
                    "LocalAddressBookRepository",
                    "An exception occurred while attempting to insert or update a set of " +
                        "contacts from the remote server.",
                    cause,
                )
            }) {
                database.transaction {
                    dtos
                        .forEach { dto ->
                            database
                                .relatedUserQueries
                                .upsert(dto.toEntity(localIdProvider.userId))
                        }

                    database.syncMetadataQueries.updateRemoteSyncTime(
                        syncedAt = Clock.System.now().toEpochMilliseconds(),
                        name = SyncEntityType.CONTACT,
                    )
                }
            }
        }

    override suspend fun addContactFromRemote(dtos: LocalCreateContactDto) =
        addContactsFromRemote(listOf(dtos))

    override fun contactsSearchQueryAsFlow(
        q: String,
        types: List<String>,
    ): Flow<List<LocalContactQueryDto>> =
        database
            .relatedUserQueries
            .contactsSearchQuery(
                userId = userId,
                q = q,
                types = types,
                emailQuery = "%$q%",
                phoneQuery = q,
                nameQuery = "$q%",
            ).asFlow()
            .mapToList(ioDispatcher)
            .map { contacts -> contacts.map { entity -> entity.toDTO() } }
            .distinctUntilChanged()
            .catch { tr ->
                Log.d(
                    "LocalAddressBookRepository",
                    "An exception occurred searching for contacts.",
                    tr,
                )
            }

    override suspend fun queryCreatedByRemoteIdAsFlow(contactRemoteId: String): Flow<Unit> =
        database
            .relatedUserQueries
            .queryExistsByContactResourceId(
                userId = userId,
                contactResourcedId = contactRemoteId,
            ).asFlow()
            .mapToOneNotNull(ioDispatcher)
            .catch { tr ->
                Log.d(
                    "LocalAddressBookRepository",
                    "An error occurred while " +
                        "attempting to check whether a contact was created.",
                    tr,
                )
            }.onCompletion {
                Log.d(
                    "LocalAddressBookRepository",
                    "The contact created query has been canceled. ",
                )
            }.map { }

    override suspend fun queryContacts(): List<LocalContactQueryDto> =
        withContext(ioDispatcher) {
            database.transactionWithResult {
                val entities =
                    createContactsQuery()
                        .executeAsList()

                val junctions =
                    entities
                        .map { e -> e.id }
                        .let { ids ->
                            database.relatedUserQueries
                                .queryGroupConversationIds(
                                    userId,
                                    ids,
                                ).executeAsList()
                                .groupBy { junc -> junc.memberId }
                        }

                entities.map { ent ->
                    ent
                        .toDTO()
                        .let { dto ->
                            val chatIds =
                                junctions[dto.resourceId]
                                    ?.map { junc -> junc.conversationId }
                                    ?: emptyList()
                            dto.copy(groupChatIds = chatIds)
                        }
                }
            }
        }

    override fun queryContactsAsFlow(): Flow<List<LocalContactQueryDto>> =
        createContactsQuery()
            .asFlow()
            .transform { query ->
                database.transactionWithResult {
                    val entities = query.executeAsList()

                    val junctions =
                        entities
                            .map { e -> e.id }
                            .let { ids ->
                                database.relatedUserQueries
                                    .queryGroupConversationIds(
                                        userId,
                                        ids,
                                    ).executeAsList()
                                    .groupBy { junc -> junc.memberId }
                            }

                    entities
                        .map { ent ->
                            ent
                                .toDTO()
                                .let { dto ->
                                    val chatIds =
                                        junctions[dto.resourceId]
                                            ?.map { junc -> junc.conversationId }
                                            ?: emptyList()
                                    dto.copy(groupChatIds = chatIds)
                                }
                        }.also { dtos -> emit(dtos) }
                }
            }.distinctUntilChanged()
            .catch { tr ->
                Log.d(
                    "LocalAddressBookRepository",
                    "An error occurred while " +
                        "attempting to query the current user's contacts.",
                    tr,
                )
            }.onCompletion {
                Log.d(
                    "LocalAddressBookRepository",
                    "The user contacts query has been canceled.",
                )
            }.flowOn(ioDispatcher)

    private fun createContactsQuery() = database.relatedUserQueries.queryContactsByUser(userId)
}
