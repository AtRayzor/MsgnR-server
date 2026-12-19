package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateContactDto
import kotlinx.coroutines.flow.Flow

interface LocalAddressBookRepository {
    suspend fun addContact(dto: LocalCreateContactDto)

    suspend fun addContactsFromRemote(dtos: List<LocalCreateContactDto>)

    suspend fun addContactFromRemote(dtos: LocalCreateContactDto)

    fun contactsSearchQueryAsFlow(
        q: String,
        types: List<String>,
    ): Flow<List<LocalContactQueryDto>>

    suspend fun queryCreatedByRemoteIdAsFlow(contactRemoteId: String): Flow<Unit>

    suspend fun queryContacts(): List<LocalContactQueryDto>

    fun queryContactsAsFlow(): Flow<List<LocalContactQueryDto>>
}
