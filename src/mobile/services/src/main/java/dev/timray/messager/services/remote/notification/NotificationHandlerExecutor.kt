package dev.timray.messager.services.remote.network.notification

import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.account.BinaryAuthorizationState
import dev.timray.messager.services.account.BinaryAuthorizationStateProvider
import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.ResourceNotificationDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

@Inject
@SingleIn(AppScope::class)
class NotificationHandlerExecutor(
    @AppCoroutineScope private val coroutineScope: CoroutineScope,
    private val notificationSource: NotificationSource,
    private val notificationHandlerSet: Set<NotificationRequestHandler>,
    private val binaryAuthorizationStateProvider: BinaryAuthorizationStateProvider,
) {
    private val lock = Any()
    private var job: Job? = null

    private val contextFlow: Flow<NotificationHandlerExecutionContext> =
        combineTransform(
            notificationSource.subscribe(SubscriptionKey),
            binaryAuthorizationStateProvider.binaryAuthorizationStateFlow,
        ) { notification, authState ->
            emit(
                NotificationHandlerExecutionContext(
                    binaryAuthorizationState = authState,
                    notification = notification,
                ),
            )
        }

    fun start() =
        synchronized(lock) {
            if (job?.isActive == true) {
                return@synchronized
            }

            job = subscribeAndStartListening()
        }

    fun stop() =
        synchronized(lock) {
            job?.cancel()
            job = null
            notificationSource.unsubscribe(SubscriptionKey)
        }

    private fun subscribeAndStartListening() =
        coroutineScope.launch {
            contextFlow
                .collect { context ->
                    when (context.binaryAuthorizationState) {
                        BinaryAuthorizationState.AUTHORIZED
                        if context.notification is ResourceNotificationDto -> {
                            runHandlers(context.notification)
                        }

                        BinaryAuthorizationState.UNAUTHORIZED -> {
                            runHandlers(context.notification)
                        }

                        else -> {}
                    }
                }
        }

    private suspend fun runHandlers(dto: NotificationDto) =
        supervisorScope {
            notificationHandlerSet
                .filterByRequest(dto)
                .map { handler -> launch { handler.handleRequest(dto) } }
                .joinAll()
        }

    private object SubscriptionKey
}

private data class NotificationHandlerExecutionContext(
    val binaryAuthorizationState: BinaryAuthorizationState,
    val notification: NotificationDto,
)
