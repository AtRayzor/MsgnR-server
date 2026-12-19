package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.services.account.accountId
import dev.timray.messager.services.account.resourceId
import dev.timray.messager.services.events.AuthenticationEvent
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenAccountStateNoneTask : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        Log.d("Tasks-auth", "Begin authorizing user account.")
        context.updateState { current ->
            when (current) {
                is AppState.Loading -> current.copy(account = AccountState.Authorizing)
                else -> current
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.Loading && context.state.account is AccountState.None
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenTokensRetrievedTask : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val event = context.event as AuthenticationEvent.TokensRetrieved
        val state = context.state as AppState.NotError
        val newAccountState =
            AccountState.LoadingInfo(
                accountId = event.tokens.accountId,
                resourceId = event.tokens.resourceId,
            )

        Log.d("Tasks-auth", "User account is authorized.")
        context.updateState {
            when (state) {
                is AppState.Loading -> {
                    state.copy(account = newAccountState)
                }

                is AppState.Running -> {
                    AppState.Loading(
                        connection = state.connection,
                        account = newAccountState,
                    )
                }
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError && (
            context.state.account is AccountState.Authorizing ||
                context.state.account is AccountState.Anonymous
        ) &&
            context.event is AuthenticationEvent.TokensRetrieved
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class WhenTokensNotFoundTask : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        val state = context.state as AppState.NotError

        Log.d("Tasks-auth", "User account is NOT authorized.")
        context.updateState {
            when (state) {
                is AppState.Loading -> {
                    AppState.Running(
                        account = AccountState.Anonymous,
                        connection = state.connection,
                    )
                }

                is AppState.Running -> {
                    state.copy(account = AccountState.Anonymous)
                }
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is AuthenticationEvent.TokensNotFound
}
