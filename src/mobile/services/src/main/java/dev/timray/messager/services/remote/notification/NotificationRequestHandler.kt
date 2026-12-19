package dev.timray.messager.services.remote.network.notification

import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.ResourceName
import dev.timray.messager.services.remote.data.dtos.notification.ResourceNotificationDto

interface NotificationRequestHandler {
    fun canHandleRequest(request: NotificationDto): Boolean

    suspend fun handleRequest(request: NotificationDto)
}

interface NotificationHandler<NR : NotificationDto> : NotificationRequestHandler

abstract class TypedNotificationHandler<NR : NotificationDto> : NotificationHandler<NR> {
    @Suppress("UNCHECKED_CAST")
    override fun canHandleRequest(request: NotificationDto): Boolean = request as NR? != null

    override suspend fun handleRequest(request: NotificationDto) {
        @Suppress("UNCHECKED_CAST")
        handle(request as NR)
    }

    protected abstract suspend fun handle(request: NR)
}

abstract class ResourceNotificationHandler<NR : ResourceNotificationDto>(
    val resourceName: ResourceName,
) : TypedNotificationHandler<NR>() {
    override fun canHandleRequest(request: NotificationDto): Boolean =
        @Suppress("UNCHECKED_CAST")
        (request as? NR)?.let { resourceRequest ->
            resourceRequest.resourceName == resourceName
        } ?: false
}

fun Set<NotificationRequestHandler>.filterByRequest(
    request: NotificationDto,
): List<NotificationRequestHandler> = filter { handler -> handler.canHandleRequest(request) }

/*abstract class NotificationHandler<NR : NotificationDto>(
    private val key: String,
    messageType: KClass<NR>,
    private val notificationRequestSource: NotificationSource,
    private val coroutineScope: CoroutineScope,
    filterPredicate: (NR) -> Boolean = { req -> req::class == messageType },
) : NotificationRequestHandler {
    protected val notificationRequestFlow: Flow<NR> =
        notificationRequestSource
            .subscribe(key)
            .filterIsInstance(messageType)
            .filter(filterPredicate)

    private var handlerJob: Job? = null

    override fun start() {
        if (handlerJob != null) {
            return
        }

        handlerJob =
            coroutineScope.launch {
                notificationRequestFlow.collect { request -> handle(request) }
            }
    }

    override fun stop() {
        handlerJob?.cancel()
        handlerJob = null
        notificationRequestSource.unsubscribe(key)
    }

    protected abstract suspend fun handle(request: NR)
}

abstract class ResourceNotificationHandler<NR : ResourceNotificationDto>(
    resourceName: ResourceName,
    messageType: KClass<NR>,
    notificationRequestSource: NotificationSource,
    coroutineScope: CoroutineScope,
) : NotificationHandler<NR>(
        resourceName.value,
        messageType,
        notificationRequestSource,
        coroutineScope,
        filterPredicate = { request -> request::class == messageType && request.resourceName == resourceName },
    )*/
