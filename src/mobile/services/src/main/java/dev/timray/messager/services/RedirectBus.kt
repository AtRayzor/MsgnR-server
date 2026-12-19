package dev.timray.messager.services

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.EventBus
import dev.timray.messager.services.events.EventPublisher
import dev.timray.messager.services.events.EventSource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope

enum class RedirectTarget {
    NONE,
    AUTHORIZED_DEFAULT_SCREEN,
    UNAUTHORIZED_DEFAULT_SCREEN,
    ACCOUNT_SUSPENDED_SCREEN,
    EMAIL_VALIDATION_SCREEN,
    ONBOARDING_SCREEN,
    OFFLINE_NOT_ONBOARDED_SCREEN,
    ERROR_SCREEN,
    LOADING_SCREEN,
}

interface RedirectPublisher : EventPublisher<RedirectTarget>

interface RedirectSource : EventSource<RedirectTarget>

/*@BindingContainer
@ContributesTo(AppScope::class)
object RedirectExchangeBindings {
    @Provides
    fun bindsToRedirectSource(
        @AppCoroutineScope scope: CoroutineScope,
    ): RedirectSource = RedirectBus(scope)

    @Provides
    fun bindsToRedirectDispatcher(
        @AppCoroutineScope scope: CoroutineScope,
    ): RedirectDispatcher = RedirectBus(scope)
}*/

@ContributesBinding(AppScope::class, binding = binding<RedirectPublisher>())
@ContributesBinding(AppScope::class, binding = binding<RedirectSource>())
@SingleIn(AppScope::class)
internal class RedirectBus(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
) : EventBus<RedirectTarget>(coroutineScope),
    RedirectSource,
    RedirectPublisher
