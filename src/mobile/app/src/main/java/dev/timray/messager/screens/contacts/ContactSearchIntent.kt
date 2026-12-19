package dev.timray.messager.screens.contacts

sealed interface ContactSearchIntent {
    data class QueryChange(
        val query: String,
    ) : ContactSearchIntent

    data class AddContact(
        val contactId: String,
    ) : ContactSearchIntent

    data class RemoveContact(
        val contactId: String,
    ) : ContactSearchIntent
}
