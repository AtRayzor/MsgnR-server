package dev.timray.messager.services.local.data.repositories

import dev.timray.messager.data.local.dtos.LocalUserProfileQueryDto
import dev.timray.messager.services.local.data.dtos.LocalCreateProfileCommandDto
import dev.timray.messager.services.local.data.dtos.LocalUserInfoQueryDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface LocalUserRepository {
    suspend fun checkLocalUserInfo(): Boolean

    suspend fun createProfile(dto: LocalCreateProfileCommandDto)

    suspend fun getUserInfo(): LocalUserInfoQueryDto?

    context(coroutineScope: CoroutineScope)
    fun getUserInfoFlow(): Flow<LocalUserInfoQueryDto?>

    suspend fun queryUserProfile(): LocalUserProfileQueryDto?

    context(coroutineScope: CoroutineScope)
    fun queryUserProfileAsFlow(): Flow<LocalUserProfileQueryDto>

    context(coroutineScope: CoroutineScope)
    fun queryNewUserProfileAsFlow(): Flow<LocalUserProfileQueryDto>
}
