package dev.timray.messager.state

data class ContactsSearchQueryState(
    val searchQuery: String = "",
    val queryTypes: List<String> = emptyList(),
)

fun contactsSearchQueryState(q: String = "") =
    ContactsSearchQueryState(
        searchQuery = q,
        queryTypes = inferSearchTypes(q),
    )

fun ContactsSearchQueryState.setQuery(q: String): ContactsSearchQueryState =
    copy(searchQuery = q, queryTypes = inferSearchTypes(q))

val ContactsSearchQueryState.canSearch
    get() = searchQuery.isNotEmpty() && queryTypes.isNotEmpty()

private fun inferSearchTypes(q: String): List<String> =
    sequence {
        if (inferEmailRegex.matches(q)) {
            yield("Email")
        }

        if (inferPhoneRegex.matches(q)) {
            yield("PhoneNumber")
        }

        if (inferNameRegex.matches(q)) {
            yield("Name")
        }
    }.toList()

private val inferEmailRegex = Regex("^[^.@]+(?:@[^.@]+)?(?:\\.[^@]+)?$")

private val inferPhoneRegex = Regex("^[\\d-()]+$")

private val inferNameRegex = Regex("^\\p{L}")
