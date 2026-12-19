package dev.timray.messager.data.remote.dtos.accounts

import dev.timray.messager.core.settings.UserPreferences

data class AccountPreferencesQueryResponseDto(
    val preferences: UserPreferences,
)
