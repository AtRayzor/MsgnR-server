package dev.timray.messager.services.account

import dev.timray.messager.services.state.AccountState

interface AccountStateStore : AccountStateProvider {
    fun updateAccountState(updater: (AccountState) -> AccountState.Some)

    fun updateAccountStateIf(
        predicate: (AccountState) -> Boolean,
        updater: (AccountState) -> AccountState.Some,
    )
}

inline fun <reified S : AccountState> AccountStateStore.updateStateWithType(noinline updater: (S) -> AccountState.Some) =
    updateAccountStateIf(predicate = { current -> current::class == S::class }) { current ->
        updater(current as S)
    }
