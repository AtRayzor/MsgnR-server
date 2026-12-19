package dev.timray.messager.services.state

import dev.timray.messager.services.account.DbUserInfoListener
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class AccountStateEntryActions
    @Inject
    constructor(
        private val userInfoListener: DbUserInfoListener,
    ) : AppStateTransitionAction {
        override suspend fun run(state: AppState) =
            suspendCancellableCoroutine { continuation ->
                onEnterAccountState(state.account)
                continuation.resume(Unit)
            }

        private fun onEnterAccountState(state: AccountState) {
            when (state) {
                AccountState.None -> { }

                is AccountState.Authorized -> {
                    userInfoListener.start()
                }

                AccountState.Authorizing -> { }

                AccountState.Anonymous -> { }

                AccountState.Loading -> { }
            }
        }
    }

@Singleton
class AccountStateExitActions
    @Inject
    constructor(
        private val userInfoListener: DbUserInfoListener,
    ) : AppStateTransitionAction {
        override suspend fun run(state: AppState) {
            onExitAccountState(state.account)
        }

        private fun onExitAccountState(state: AccountState) {
            when (state) {
                AccountState.None -> {}

                is AccountState.Authorized -> {
                    userInfoListener.start()
                }

                AccountState.Authorizing -> {}

                AccountState.Anonymous -> {}

                AccountState.Loading -> {}
            }
        }
    }
