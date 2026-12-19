package dev.timray.messager.services.data.remote.repositories

import dev.timray.messager.data.remote.dtos.contacts.AddContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.BlockUserCommandDto
import dev.timray.messager.data.remote.dtos.contacts.ContactQueryDto
import dev.timray.messager.data.remote.dtos.contacts.ContactQueryResponseDto
import dev.timray.messager.data.remote.dtos.contacts.RemoveContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.UnblockUserCommandDto
import dev.timray.messager.data.remote.dtos.contacts.UserSearchQueryDto

interface RemoteAddressBookRepository {
    suspend fun queryContact(dto: ContactQueryDto): RepositoryResponse<ContactQueryResponseDto, RepositoryError>

    suspend fun addContact(dto: AddContactCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun removeContact(dto: RemoveContactCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun blockUser(dto: BlockUserCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun unblockUser(dto: UnblockUserCommandDto): RepositoryResponse<Unit, RepositoryError>

    suspend fun searchUsers(dto: UserSearchQueryDto): RepositoryResponse<List<ContactQueryResponseDto>, RepositoryError>
}
