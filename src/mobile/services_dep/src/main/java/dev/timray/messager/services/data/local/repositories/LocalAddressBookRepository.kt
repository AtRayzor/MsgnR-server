package dev.timray.messager.services.data.local.repositories

import dev.timray.messager.services.data.local.dtos.LocalContactQueryDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface LocalAddressBookRepository {
    suspend fun fetchUserContacts(): List<LocalContactQueryDto>

    context(coroutineContext: CoroutineScope)
    fun fetchUserContactsAsFlow(): Flow<List<LocalContactQueryDto>>
}
