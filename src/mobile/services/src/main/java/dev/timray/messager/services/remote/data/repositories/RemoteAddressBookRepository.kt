package dev.timray.messager.services.remote.data.repositories

import dev.timray.messager.services.remote.data.dtos.contacts.AddContactCommandDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsBulkQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactsSearchQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.MatchContactsQueryDto

interface RemoteAddressBookRepository {
    // suspend fun queryContact(dto: ContactQueryDto): RepositoryResponse<ContactQueryResponseDto>

    suspend fun contactsBulkQuery(
        dto: ContactsBulkQueryDto,
    ): RepositoryResponse<List<ContactQueryResponseDto>>

    suspend fun addContact(dto: AddContactCommandDto): RepositoryResponse<Unit>

    // suspend fun removeContact(dto: RemoveContactCommandDto): RepositoryResponse<Unit>

    // suspend fun blockUser(dto: BlockUserCommandDto): RepositoryResponse<Unit>

    // suspend fun unblockUser(dto: UnblockUserCommandDto): RepositoryResponse<Unit>

    suspend fun matchContacts(
        dtos: List<MatchContactsQueryDto>,
    ): RepositoryResponse<List<ContactQueryResponseDto>>

    suspend fun searchUsers(
        dto: ContactsSearchQueryDto,
    ): RepositoryResponse<List<ContactQueryResponseDto>>
}
