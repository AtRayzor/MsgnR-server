package dev.timray.messager.services.account

import dev.timray.messager.di.IOCoroutineDispatcher
import dev.timray.messager.services.data.remote.repositories.RemoteAuthRepository
import dev.timray.messager.services.state.AccountState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

interface SignOutService {
    suspend fun signOut()
}

@Singleton
internal class SignOutServiceImpl
    @Inject
    constructor(
        @IOCoroutineDispatcher private val dispatcher: CoroutineDispatcher,
        private val accountStateProvider: AccountStateProvider,
        private val authRepository: RemoteAuthRepository,
    ) : SignOutService {
        private val accountState
            get() = accountStateProvider.accountState

        override suspend fun signOut() {
            withContext(dispatcher) {
                accountState.also { state ->
                    if (state !is AccountState.Authorized) return@also

                    authRepository.signOut()
                }
            }
        }
    }
