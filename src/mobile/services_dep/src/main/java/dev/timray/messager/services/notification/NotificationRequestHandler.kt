package dev.timray.messager.services.notification

import dev.timray.messager.data.remote.dtos.notification.NotificationRequestDto
import dev.timray.messager.data.remote.dtos.notification.ResourceName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import kotlin.reflect.KClass

interface NotificationRequestHandler {
    fun start()

    fun stop()
}

abstract class NotificationHandler<NR : NotificationRequestDto>(
    resourceName: ResourceName,
    messageType: KClass<NR>,
    notificationRequestSource: NotificationRequestSource,
    private val coroutineScope: CoroutineScope,
) : NotificationRequestHandler {
    protected val notificationRequestFlow: Flow<NR> =
        notificationRequestSource
            .notificationRequestFlow
            .filterIsInstance(messageType)
            .filter { request -> request.resourceName == resourceName }

    private var handlerJob: Job? = null

    override fun start() {
        handlerJob =
            coroutineScope.launch {
                notificationRequestFlow.collect { request -> handle(request) }
            }
    }

    override fun stop() {
        handlerJob?.cancel()
        handlerJob = null
    }

    protected abstract suspend fun handle(request: NR)
}
