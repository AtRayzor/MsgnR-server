package dev.timray.messager.data.remote.clients

import dev.timray.messager.core.config.NetworkAddresses
import dev.timray.messager.data.remote.contracts.contacts.AddContactCommand
import dev.timray.messager.data.remote.contracts.contacts.ContactQueryResponse
import dev.timray.messager.data.remote.contracts.contacts.ContactsBulkQuery
import dev.timray.messager.data.remote.contracts.contacts.ContactsSearchQuery
import dev.timray.messager.data.remote.contracts.contacts.MatchContactsQuery
import dev.timray.messager.services.data.remote.clients.ApiClient
import dev.zacsweers.metro.Inject
import io.ktor.client.HttpClient

@Inject
class AddressBookEndpointsApi(
    networkAddresses: NetworkAddresses,
    httpClient: HttpClient,
) : ApiClient(
        baseUrl = "${networkAddresses.apiUrl}/address-book",
        httpClient,
    ) {
    suspend fun addContact(command: AddContactCommand) =
        post<Unit, AddContactCommand>("/contact:add-or-update", command)

    suspend fun bulkQueryContacts(query: ContactsBulkQuery) =
        post<List<ContactQueryResponse>, ContactsBulkQuery>("/contacts:bulk-query", query)

    suspend fun matchContactsQuery(query: MatchContactsQuery) =
        post<List<ContactQueryResponse>, MatchContactsQuery>("/contacts:match", query)

    suspend fun contactSearch(query: ContactsSearchQuery) =
        post<List<ContactQueryResponse>, ContactsSearchQuery>("/users:search", query)
}
