package dev.timray.messager.screens.chats.model

import dev.timray.messager.core.contacts.Contact
import dev.timray.messager.services.local.data.dtos.LocalContactQueryDto
import dev.timray.messager.services.remote.data.dtos.contacts.ContactQueryResponseDto

sealed interface NewChatIntent {
    data class AddNewChatFromLocal(
        val contact: LocalContactQueryDto,
    ) : NewChatIntent

    data class AddNewChatFromRemote(
        val contact: Contact,
    ) : NewChatIntent

    data class SetSearchQuery(
        val q: String,
    ) : NewChatIntent
}
