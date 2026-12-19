package dev.timray.messager.services.state

import dev.timray.messager.core.accounts.UserInfo
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.account.AccountStateProvider
import dev.timray.messager.services.account.AccountStateStore
import dev.timray.messager.services.connection.ConnectionState
import dev.timray.messager.services.connection.ConnectionStateStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

interface AppStateProvider : AccountStateProvider {
    val appStateFlow: StateFlow<AppState>

    val state: AppState
}

@Singleton
class AppStateStore
    @Inject
    constructor(
        @AppCoroutineScope private val coroutineScope: CoroutineScope,
    ) : AccountStateStore,
        AppStateProvider,
        ConnectionStateStore {
        @OnEntry
        @Inject
        lateinit var onEntrySet: Set<@JvmSuppressWildcards AppStateTransitionAction>

        @OnExit
        @Inject
        lateinit var onOnExitSet: Set<@JvmSuppressWildcards AppStateTransitionAction>

        private val lock = Mutex()

        override val appStateFlow: StateFlow<AppState>
            field = MutableStateFlow<AppState>(AppState.Loading())

        override val state: AppState
            get() = appStateFlow.value

        override val accountStateFlow: StateFlow<AccountState> =
            appStateFlow
                .map { state -> state.account }
                .stateIn(coroutineScope, started = SharingStarted.Lazily, initialValue = AccountState.None)

        override val accountState: AccountState
            get() = state.account

        override val connectionStateFlow: Flow<ConnectionState> =
            appStateFlow
                .map { state -> state.connection }
                .stateIn(coroutineScope, started = SharingStarted.Lazily, initialValue = ConnectionState.None)

        override val connectionState: ConnectionState
            get() = state.connection

        override fun getAuthorizedAccountState(): AccountState.Authorized =
            accountState as? AccountState.ConnectedAuthorized ?: error("The user is unauthorized.")

        override fun getOnboardedUserInfo(): UserInfo.Onboarded =
            (getAuthorizedAccountState() as? AccountState.ConnectedAuthorized.Onboarded)?.userInfo
                ?: error("The user has not yet completed the onboarding process")

        override fun updateAccountState(updater: (AccountState) -> AccountState.Some) {
            setAccountState(updater)
        }

        override fun updateAccountStateIf(
            predicate: (AccountState) -> Boolean,
            updater: (AccountState) -> AccountState.Some,
        ) {
            setAccountState { current ->
                if (predicate(current)) {
                    updater(current)
                } else {
                    current as? AccountState.Some
                        ?: error("The account state is not permitted to remain in the initial None state upon transition.")
                }
            }
        }

        override fun updateConnectionState(updater: (ConnectionState) -> ConnectionState.Some) {
            setConnectionState(updater)
        }

        override fun updateConnectionStateIf(
            predicate: (ConnectionState) -> Boolean,
            updater: (ConnectionState) -> ConnectionState.Some,
        ) {
            setConnectionState { current ->
                if (predicate(current)) {
                    updater(current)
                } else {
                    current as? ConnectionState.Some
                        ?: error("The connection state is not permitted to remain in the initial None state upon transition.")
                }
            }
        }

        private fun setAccountState(updater: (AccountState) -> AccountState.Some) {
            appStateFlow.update { current ->
                val updatedAccountState = updater(current.account)
                if (updatedAccountState == current.account) {
                    return@update current
                }

                when (current) {
                    is AppState.Loading -> {
                        current.copy(account = updatedAccountState)
                    }

                    is AppState.Running -> {
                        if (updatedAccountState is AccountState.Running) {
                            current.copy(account = updatedAccountState)
                        } else {
                            current
                        }
                    }

                    else -> {
                        current
                    }
                }
            }
        }

        private fun setConnectionState(updater: (ConnectionState) -> ConnectionState.Some) {
            appStateFlow.update { current ->
                val updatedConnectionState = updater(current.connection)
                if (current.connection == updatedConnectionState) {
                    return@update current
                }

                when (current) {
                    is AppState.Loading -> {
                        current.copy(connection = updatedConnectionState)
                    }

                    is AppState.Running -> {
                        if (updatedConnectionState is ConnectionState.Running) {
                            current.copy(connection = updatedConnectionState)
                        } else {
                            current
                        }
                    }

                    is AppState.Error -> {
                        current
                    }
                }
            }
        }

        private fun updateState(updater: (AppState) -> AppState) {
            coroutineScope.launch {
                lock.withLock {
                    val currentState = state
                    onOnExitSet.forEach { action ->
                        action.run(currentState)
                    }
                    val targetState = transformTargetState(updater(currentState))
                    onEntrySet.forEach { action ->
                        action.run(currentState)
                    }

                    appStateFlow.update { targetState }
                }
            }
        }
    }

private fun transformTargetState(target: AppState) =
    when (target) {
        is AppState.Loading -> {
            if (target.connection is ConnectionState.Running && target.account is AccountState.Running) {
                AppState.Running(connection = target.connection, account = target.account)
            } else {
                target
            }
        }

        else -> {
            target
        }
    }
