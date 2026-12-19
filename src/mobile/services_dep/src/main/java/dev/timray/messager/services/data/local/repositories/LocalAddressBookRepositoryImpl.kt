package dev.timray.messager.data.local.repositories

import app.cash.sqldelight.Query
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.data.local.db.Database
import dev.timray.messager.services.data.local.db.QueryByUserResourceId
import dev.timray.messager.services.data.local.dtos.LocalContactQueryDto
import dev.timray.messager.services.data.local.mappers.toDTO
import dev.timray.messager.services.data.local.repositories.LocalAddressBookRepository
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

internal class LocalAddressBookRepositoryImpl
    @Inject
    constructor(
        accountStateProvider: AccountStateProvider,
        private val database: Database,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : LocalAddressBookRepository {
        private val userResourceId = accountStateProvider.getAuthorizedAccountState().resourceId

        override suspend fun fetchUserContacts() =
            database.transactionWithResult {
                fetchUserContactsQuery().executeAsList().map { contact -> contact.toDTO() }
            }

        context(coroutineContext: CoroutineScope)
        override fun fetchUserContactsAsFlow(): Flow<List<LocalContactQueryDto>> =
            fetchUserContactsQuery()
                .asFlow()
                .mapToList(dispatcher)
                .map { contacts -> contacts.map { c -> c.toDTO() } }
                .distinctUntilChanged()
                .buffer(capacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)
                .shareIn(coroutineContext, started = SharingStarted.Lazily, replay = 1)

        private fun fetchUserContactsQuery(): Query<QueryByUserResourceId> = database.contactQueries.queryByUserResourceId(userResourceId)
    }
