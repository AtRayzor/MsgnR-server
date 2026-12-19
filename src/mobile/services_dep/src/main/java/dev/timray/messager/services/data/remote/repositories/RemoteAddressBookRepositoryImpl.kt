package dev.timray.messager.services.data.repositories

import dev.timray.messager.data.remote.dtos.contacts.AddContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.BlockUserCommandDto
import dev.timray.messager.data.remote.dtos.contacts.ContactQueryDto
import dev.timray.messager.data.remote.dtos.contacts.RemoveContactCommandDto
import dev.timray.messager.data.remote.dtos.contacts.UnblockUserCommandDto
import dev.timray.messager.data.remote.dtos.contacts.UserSearchQueryDto
import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.clients.AddressBookEndpointsApi
import dev.timray.messager.services.data.remote.mappings.toCommand
import dev.timray.messager.services.data.remote.mappings.toQuery
import dev.timray.messager.services.data.remote.repositories.RemoteAddressBookRepository
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

internal class RemoteAddressBookRepositoryImpl
    @Inject
    constructor(
        private val endpointsApi: AddressBookEndpointsApi,
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
    ) : RemoteAddressBookRepository {
        override suspend fun queryContact(dto: ContactQueryDto) = endpointsApi.queryContact(dto.toQuery()).toRepositoryResponse()

        override suspend fun addContact(dto: AddContactCommandDto) = endpointsApi.addContact(dto.toCommand()).toRepositoryResponse()

        override suspend fun removeContact(dto: RemoveContactCommandDto) =
            endpointsApi.removeContact(dto.toCommand()).toRepositoryResponse()

        override suspend fun blockUser(dto: BlockUserCommandDto) = endpointsApi.blockUser(dto.toCommand()).toRepositoryResponse()

        override suspend fun unblockUser(dto: UnblockUserCommandDto) = endpointsApi.unblockUser(dto.toCommand()).toRepositoryResponse()

        override suspend fun searchUsers(dto: UserSearchQueryDto) = endpointsApi.searchUsers(dto.toQuery()).toRepositoryResponse()
    }
