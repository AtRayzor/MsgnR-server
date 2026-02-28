package dev.timray.messager.data.services

import dev.timray.messager.data.contracts.contacts.ContactsQueryEndpointResponseModel
import retrofit2.http.GET
import retrofit2.http.Header

interface AddressBookApiService {
    @GET("address-book/contacts")
    suspend fun queryUserContacts(
        @Header("Authorization") authHeader: String
    ): List<ContactsQueryEndpointResponseModel>
}