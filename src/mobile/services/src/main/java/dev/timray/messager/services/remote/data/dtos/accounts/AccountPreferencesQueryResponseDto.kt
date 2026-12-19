package dev.timray.messager.services.remote.data.dtos.accounts

import dev.timray.messager.core.settings.UserPreferences

data class AccountPreferencesQueryResponseDto(
    val preferences: UserPreferences,
)
