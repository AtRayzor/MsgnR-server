package dev.timray.messager.services.events

import dev.timray.messager.core.accounts.UserInfo

sealed interface UserInfoEvent : AppEvent {
    object UserInfoNotFound : UserInfoEvent

    data class UserInfoFound(
        val info: UserInfo.Loaded,
    ) : UserInfoEvent
}
