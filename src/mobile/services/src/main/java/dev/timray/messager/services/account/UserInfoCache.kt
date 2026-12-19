package dev.timray.messager.services.account

import android.util.Log
import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.local.data.mappings.toUserInfo
import dev.timray.messager.services.local.data.repositories.LocalUserRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@Inject
@SingleIn(AppScope::class)
internal class UserInfoCache(
    @AppCoroutineScope coroutineScope: CoroutineScope,
    val repository: LocalUserRepository,
) {
    val userInfoFlow: Flow<UserInfo>
        field =
        with(coroutineScope) {
            repository
                .getUserInfoFlow()
                .distinctUntilChanged()
                .map { dto ->
                    (dto?.toUserInfo() ?: UserInfo.NotFound)
                        .also { userInfo ->
                            Log.d("UserInfoCache", "User info has type '${userInfo::class}'.")
                        }
                }.stateIn(coroutineScope, started = SharingStarted.Lazily, UserInfo.Loading)
        }

    val userInfo: UserInfo
        get() = userInfoFlow.value
}
