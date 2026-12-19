package dev.timray.messager.services.remote.data.dtos.contacts

data class ContactsSearchQueryDto(
    val q: String,
    val types: List<String>,
)
