package dev.timray.messager.data.repositories

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.data.local.db.Database
import dev.timray.messager.services.data.local.db.QueryByResourceId
import dev.timray.messager.services.data.local.dtos.LocalUserInfoQueryDto
import dev.timray.messager.services.data.local.mappers.toDTO
import dev.timray.messager.services.data.local.mappers.toInfoDTO
import dev.timray.messager.services.data.repositories.LocalUserRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import javax.inject.Inject

class LocalUserRepositoryImpl
    @Inject
    constructor(
        accountStateProvider: AccountStateProvider,
        private val database: Database,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : LocalUserRepository {
        val resourceId = accountStateProvider.getAuthorizedAccountState().resourceId

        override suspend fun checkLocalUserInfo(): Boolean =
            withContext(dispatcher) {
                database.transactionWithResult {
                    database.userQueries.queryUserExistsByResourceId(resourceId).executeAsOneOrNull() == 1L
                }
            }

        override suspend fun getUserInfo(): LocalUserInfoQueryDto? =
            withContext(dispatcher) {
                database
                    .transactionWithResult {
                        getUserInfoQuery().executeAsOneOrNull()
                    }?.toInfoDTO()
            }

        context(coroutineScope: CoroutineScope)
        override fun getUserInfoFlow(): Flow<LocalUserInfoQueryDto> =
            getUserInfoQuery()
                .asFlow()
                .mapToOneOrNull(dispatcher)
                .distinctUntilChanged()
                .filterNotNull()
                .map { queryByResourceId -> queryByResourceId.toInfoDTO() }
                .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                .shareIn(coroutineScope, replay = 1, started = SharingStarted.Lazily)

        override suspend fun queryUserProfile() =
            withContext(dispatcher) {
                database.transactionWithResult {
                    getUserProfileQuery(resourceId).executeAsOneOrNull()?.toDTO()
                }
            }

        context(coroutineScope: CoroutineScope)
        override fun queryUserProfileAsFlow() =
            getUserProfileQuery(resourceId)
                .asFlow()
                .mapToOneOrNull(dispatcher)
                .distinctUntilChanged()
                .filterNotNull()
                .map { entity -> entity.toDTO() }
                .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                .shareIn(coroutineScope, replay = 1, started = SharingStarted.Lazily)

        private fun getUserInfoQuery(): Query<QueryByResourceId> = database.userQueries.queryByResourceId(resourceId)

        private fun getUserProfileQuery(resourceId: String) = database.userQueries.queryUserProfile(resourceId)
    }
