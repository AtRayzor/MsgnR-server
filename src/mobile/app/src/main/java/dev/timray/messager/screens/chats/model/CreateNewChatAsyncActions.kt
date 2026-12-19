package dev.timray.messager.screens.chats.model

sealed interface CreateNewChatAsyncActions {
    object GoToActiveChat : CreateNewChatAsyncActions
}
