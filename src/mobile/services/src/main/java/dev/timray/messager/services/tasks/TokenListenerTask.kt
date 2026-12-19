package dev.timray.messager.services.tasks

import android.util.Log
import dev.timray.messager.services.account.AuthenticationTokens
import dev.timray.messager.services.account.AuthenticationTokensStore
import dev.timray.messager.services.events.AuthenticationEvent
import dev.timray.messager.services.events.EventDispatcher
import dev.timray.messager.services.state.AccountState
import dev.timray.messager.services.state.AppState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class TokenListenerTask(
    private val tokensStore: AuthenticationTokensStore,
    private val eventDispatcher: EventDispatcher,
) : ConditionalBackgroundTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        tokensStore
            .authTokensFlow
            .collect { tokens ->
                handleTokens(tokens)
            }
    }

    private suspend fun handleTokens(tokens: AuthenticationTokens) {
        when (tokens) {
            AuthenticationTokens.None -> {
                Log.d("Tasks-tokens", "The token store emitted no tokens.")
                eventDispatcher.dispatch(AuthenticationEvent.TokensNotFound)
            }

            is AuthenticationTokens.Some -> {
                Log.d(
                    "Tasks-tokens",
                    "The token store emitted auth tokens of type  '${tokens::class}'.",
                )

                eventDispatcher.dispatch(
                    AuthenticationEvent.TokensRetrieved(tokens),
                )
            }
        }
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.state.account is AccountState.Some
}
