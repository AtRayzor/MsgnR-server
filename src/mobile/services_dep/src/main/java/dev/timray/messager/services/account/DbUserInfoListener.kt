package dev.timray.messager.services.account

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.data.repositories.LocalUserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DbUserInfoListener
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
        private val userRepository: LocalUserRepository,
        private val accountEventDispatcher: AccountEventDispatcher,
    ) {
        private var job: Job? = null

        fun start() {
            if (job != null) {
                return
            }

            job = coroutineScope.launch { listen() }
        }

        fun stop() {
            job?.cancel()
            job = null
        }

        private suspend fun listen() =
            supervisorScope {
                userRepository.getUserInfoFlow().collect { dto ->
                    when (val info = dto.toUserInfo()) {
                        is UserInfo.OfflineLoaded -> {
                            accountEventDispatcher.dispatch(AccountEvent.OfflineUserInfoLoaded(info))
                        }

                        is UserInfo.ConnectedLoaded -> {
                            accountEventDispatcher.dispatch(AccountEvent.ConnectedUserInfoLoaded(info))
                        }

                        UserInfo.Loading -> {}
                    }
                }
            }
    }
