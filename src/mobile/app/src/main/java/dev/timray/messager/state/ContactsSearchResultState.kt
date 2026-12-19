package dev.timray.messager.state

import dev.timray.messager.core.contacts.Contact

data class ContactsSearchResultState(
    val searchResults: List<Contact> = emptyList(),
    val errorMessage: String? = null,
    val activeContactIds: List<String> = emptyList(),
) {
    companion object {
        fun fromResults(results: List<Contact>): ContactsSearchResultState =
            ContactsSearchResultState(
                searchResults = results,
                activeContactIds = computeActiveContactIds(results),
            )
    }
}

fun ContactsSearchResultState.update(updatedResults: List<Contact>): ContactsSearchResultState =
    copy(searchResults = updatedResults, activeContactIds = computeActiveContactIds(searchResults))

private fun computeActiveContactIds(results: List<Contact>) =
    results
        .filter { res ->
            res.pairChatId != null || res.groupChatIds.isNotEmpty()
        }.map { res ->
            res.resourceId
        }
