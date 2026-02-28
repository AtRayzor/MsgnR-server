package dev.timray.messager.data.repositories

import com.google.gson.Gson
import dev.timray.messager.data.services.AddressBookApiService
import dev.timray.messager.services.UserManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressBookRepository @Inject constructor(
    gson: Gson,
    val apiService: AddressBookApiService,
    val userManager: UserManager
) : DataRepository(gson) {
    suspend fun fetchUserContacts()  = send {
        val contacts = apiService.queryUserContacts(userManager.getBearerHeaderValue())
        RepositoryResponse.Success(contacts)
    }
}