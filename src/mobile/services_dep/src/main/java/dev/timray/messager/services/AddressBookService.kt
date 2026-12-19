package dev.timray.messager.services

/*@Singleton
class AddressBookService
    @Inject
    constructor(
        private val repository: RemoteAddressBookRepository,
    ) {
        context(coroutineScope: CoroutineScope)
        val contactsFlow: SharedFlow<List<ContactQueryResponseDto>>
            get() =
                repository
                    .fetchUserContacts()
                    .shareIn(coroutineScope, SharingStarted.Lazily, replay = 2)

        context(coroutineScope: CoroutineScope)
        fun queryContact(contactId: String) =
            repository.queryContact(contactId).shareIn(
                coroutineScope,
                SharingStarted.Lazily,
                replay = 2,
            )

        suspend fun addContact(contactId: String) {
            repository.addContact(contactId)
        }

        suspend fun removeContact(contactId: String) {
            repository.removeContact(contactId)
        }

        suspend fun blockAccount(blockAccountId: String) {
            repository.blockAccount(blockAccountId)
        }

        suspend fun unblockAccount(unblockAccount: String) {
            repository.unblockAccount(unblockAccount)
        }

        suspend fun searchContacts(q: String) {
            TODO()
        }

        suspend fun searchForNewContacts(
            query: String,
            queryType: String,
        ): List<ContactQueryResponseDto> =
            when (val response = repository.searchForNewContacts(query, queryType)) {
                is RepositoryResponse.Error<*, *> -> {
                    listOf()
                }

                is RepositoryResponse.Success<List<ContactQueryResponseDto>, *> -> {
                    response.data
                }
            }
    }*/
