package dev.timray.messager.data.local.repositories

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneNotNull
import app.cash.sqldelight.coroutines.mapToOneOrNull
import dev.timray.messager.core.accounts.AccountStatus
import dev.timray.messager.data.bridge.account.toProfileEntityOrNull
import dev.timray.messager.data.local.db.Database
import dev.timray.messager.data.local.db.QueryUserProfile
import dev.timray.messager.data.local.dtos.LocalUserProfileQueryDto
import dev.timray.messager.data.local.mappings.toEntity
import dev.timray.messager.data.remote.contracts.accounts.NewUserInfoQueryResponse
import dev.timray.messager.data.remote.contracts.accounts.UpdatedUserInfoQueryResponse
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.RemoteUserIds
import dev.timray.messager.services.account.UserIdsProvider
import dev.timray.messager.services.account.getResourceId
import dev.timray.messager.services.data.local.mappers.toDTO
import dev.timray.messager.services.data.local.mappers.toEntity
import dev.timray.messager.services.data.local.mappers.toInfoDTO
import dev.timray.messager.services.data.local.mappers.toSyncDTO
import dev.timray.messager.services.data.local.mappers.toUserEntity
import dev.timray.messager.services.local.data.dtos.LocalCreateProfileCommandDto
import dev.timray.messager.services.local.data.dtos.LocalUserInfoQueryDto
import dev.timray.messager.services.local.data.repositories.LocalUserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

internal interface InternalLocalUserRepository : LocalUserRepository {
    suspend fun insertUser(response: NewUserInfoQueryResponse)

    suspend fun updateUser(response: UpdatedUserInfoQueryResponse)
}

@Inject
@ContributesBinding(AppScope::class, binding = binding<LocalUserRepository>())
@ContributesBinding(AppScope::class, binding = binding<InternalLocalUserRepository>())
internal class LocalUserRepositoryImpl(
    private val database: Database,
    private val idsProvider: UserIdsProvider,
    @IOCoroutineDispatcher private val ioDispatcher: CoroutineDispatcher,
) : InternalLocalUserRepository {
    private val resourceId: String
        get() = idsProvider.getResourceId()

    override suspend fun insertUser(response: NewUserInfoQueryResponse) =
        withContext(ioDispatcher) {
            database.transaction {
                response
                    .toUserEntity()
                    .also { userEntity ->
                        database.userQueries.insert(userEntity)
                        response
                            .toProfileEntityOrNull(userEntity.id)
                            ?.also { profile ->
                                database.userProfileQueries.insert(profile)
                            }
                    }
            }
        }

    override suspend fun updateUser(response: UpdatedUserInfoQueryResponse) =
        withContext(ioDispatcher) {
            database.transaction {
                database.userQueries.update(
                    resourceId = response.resourceId,
                    accountStatus = response.accountStatus,
                    email = response.email,
                    emailStatus = response.emailStatus,
                    updatedAt = response.updatedAt,
                )

                database.userProfileQueries.update(
                    resourceId = response.resourceId,
                    givenName = response.givenName,
                    familyName = response.familyName,
                    displayName = response.displayName,
                    phoneNumber = response.phoneNumber,
                )
            }
        }

    override suspend fun checkLocalUserInfo(): Boolean =
        withContext(ioDispatcher) {
            when (val ids = idsProvider.remote) {
                RemoteUserIds.None -> {
                    false
                }

                is RemoteUserIds.Content -> {
                    database.transactionWithResult {
                        database.userQueries
                            .queryUserExistsByResourceId(
                                ids.resourceId,
                            ).executeAsOneOrNull() ==
                            1L
                    }
                }
            }
        }

    override suspend fun createProfile(dto: LocalCreateProfileCommandDto) {
        val remoteIds = idsProvider.remote

        if (remoteIds !is RemoteUserIds.Content) {
            return
        }

        val resourceId = remoteIds.resourceId

        withContext(ioDispatcher) {
            database.transaction {
                val userId =
                    database.userQueries
                        .queryLocalId(resourceId)
                        .executeAsOneOrNull() ?: return@transaction

                database.userProfileQueries.insert(dto.toEntity(userId))
                database.syncOutboxQueries.insert(dto.toSyncDTO().toEntity())
                database.userQueries.updateAccountStatus(AccountStatus.Active, resourceId)
                database.userQueries.updateProfileId(dto.profileId, resourceId)
            }
        }
    }

    override suspend fun getUserInfo(): LocalUserInfoQueryDto? =
        createUserInfoQuery()
            .transform { query ->
                database
                    .transactionWithResult {
                        query?.executeAsOneOrNull()?.toInfoDTO()
                    }?.also { result ->
                        emit(result)
                    }
            }.first()

    @OptIn(FlowPreview::class)
    context(coroutineScope: CoroutineScope)
    override fun getUserInfoFlow(): Flow<LocalUserInfoQueryDto?> =
        createUserInfoQuery()
            .filterNotNull()
            .mapToOneOrNull(ioDispatcher)
            .debounce(50.milliseconds)
            .distinctUntilChanged()
            .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
            .map { res -> res?.toInfoDTO() }

    override suspend fun queryUserProfile(): LocalUserProfileQueryDto? =
        createUserProfileQuery()
            .transform { query ->
                database.transactionWithResult {
                    query
                        ?.executeAsOneOrNull()
                        ?.toDTO()
                        .also { result -> emit(result) }
                }
            }.first()

    @OptIn(FlowPreview::class)
    context(coroutineScope: CoroutineScope)
    override fun queryUserProfileAsFlow(): Flow<LocalUserProfileQueryDto> =
        createUserProfileQuery()
            .filterNotNull()
            .mapToOneNotNull(ioDispatcher)
            .debounce(50.milliseconds)
            .distinctUntilChanged()
            .map { res -> res.toDTO() }

    context(coroutineScope: CoroutineScope)
    override fun queryNewUserProfileAsFlow(): Flow<LocalUserProfileQueryDto> =
        createUserProfileQuery()
            .filterNotNull()
            .mapToOneNotNull(ioDispatcher)
            .map { res -> res.toDTO() }
            .distinctUntilChanged()

    private fun createUserInfoQuery() =
        idsProvider
            .remoteFlow
            .transform { ids ->
                when (ids) {
                    is RemoteUserIds.Content -> {
                        database.userProfileQueries
                            .queryByResourceId(ids.resourceId)
                            .asFlow()
                            .collect { query -> emit(query) }
                    }

                    RemoteUserIds.None -> {
                        emit(null)
                    }
                }
            }

    private fun createUserProfileQuery(): Flow<Query<QueryUserProfile>?> =
        idsProvider
            .remoteFlow
            .transform { ids ->
                when (ids) {
                    is RemoteUserIds.Content -> {
                        database.userProfileQueries
                            .queryUserProfile(ids.resourceId)
                            .asFlow()
                            .collect { query -> emit(query) }
                    }

                    RemoteUserIds.None -> {
                        emit(null)
                    }
                }
            }
}
