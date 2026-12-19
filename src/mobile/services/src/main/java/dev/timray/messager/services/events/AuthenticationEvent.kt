package dev.timray.messager.services.events

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.account.AuthenticationTokens
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope

sealed interface AuthenticationEvent : AppEvent {
    object RequestUnauthorized : AuthenticationEvent

    object AuthorizationRevoked : AuthenticationEvent

    object TokensNotFound : AuthenticationEvent

    class TokensRetrieved(
        val tokens: AuthenticationTokens.Some,
    ) : AuthenticationEvent
}

sealed interface AuthEventSource : EventSource<AuthenticationEvent>

sealed interface AuthEventPublisher : EventPublisher<AuthenticationEvent>

@ContributesBinding(AppScope::class, binding = binding<AuthEventSource>())
@ContributesBinding(AppScope::class, binding = binding<AuthEventPublisher>())
@SingleIn(AppScope::class)
internal class AuthEventBus(
    @AppCoroutineScope coroutineScope: CoroutineScope,
) : EventBus<AuthenticationEvent>(
        coroutineScope,
    ),
    AuthEventSource,
    AuthEventPublisher
