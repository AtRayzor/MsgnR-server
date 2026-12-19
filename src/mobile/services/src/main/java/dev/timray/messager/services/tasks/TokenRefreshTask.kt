package dev.timray.messager.services.tasks

import dev.timray.messager.services.account.AuthTokenRefresher
import dev.timray.messager.services.events.AuthenticationEvent
import dev.timray.messager.services.state.AppState
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<Task>())
internal class TokenRefreshTask(
    private val tokenRefresher: AuthTokenRefresher,
) : ConditionalTask {
    context(context: ConditionalTaskContext)
    override suspend fun run() {
        tokenRefresher.refreshTokens()
    }

    context(context: ConditionalTaskContext)
    override fun shouldRun(): Boolean =
        context.state is AppState.NotError &&
            context.event is AuthenticationEvent.RequestUnauthorized
}
