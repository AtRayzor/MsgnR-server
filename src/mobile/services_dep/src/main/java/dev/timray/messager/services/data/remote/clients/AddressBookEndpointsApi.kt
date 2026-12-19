package dev.timray.messager.services.data.remote.clients

import dev.timray.messager.services.data.remote.contracts.contacts.AddContactCommand
import dev.timray.messager.services.data.remote.contracts.contacts.BlockUserCommand
import dev.timray.messager.services.data.remote.contracts.contacts.ContactQuery
import dev.timray.messager.services.data.remote.contracts.contacts.ContactQueryResponse
import dev.timray.messager.services.data.remote.contracts.contacts.ContactsSearchQuery
import dev.timray.messager.services.data.remote.contracts.contacts.RemoveContactCommand
import dev.timray.messager.services.data.remote.contracts.contacts.UnblockUserCommand
import io.ktor.client.HttpClient
import javax.inject.Inject

class AddressBookEndpointsApi
    @Inject
    constructor(
        @BaseApiUrl baseUrl: String,
        httpClient: HttpClient,
    ) : ApiClient("$baseUrl/address-book", httpClient) {
        suspend fun queryContact(query: ContactQuery) = post<ContactQueryResponse, ContactQuery>("/contact:query", query)

        suspend fun addContact(command: AddContactCommand) = post<Unit, AddContactCommand>("/contact:add", command)

        suspend fun removeContact(command: RemoveContactCommand) = post<Unit, RemoveContactCommand>("/contact:remove", command)

        suspend fun blockUser(command: BlockUserCommand) = post<Unit, BlockUserCommand>("/user:block", command)

        suspend fun unblockUser(command: UnblockUserCommand) = post<Unit, UnblockUserCommand>("/user:unblock", command)

        suspend fun searchUsers(query: ContactsSearchQuery) = post<List<ContactQueryResponse>, ContactsSearchQuery>("/users:search", query)
    }
