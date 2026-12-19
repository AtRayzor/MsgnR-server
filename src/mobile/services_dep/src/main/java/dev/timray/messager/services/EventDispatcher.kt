package dev.timray.messager.services

/*interface EventDispatcher {
    suspend fun dispatch(event: AuthEvent)
}

interface EventProvider {
    val eventFlow: SharedFlow<AuthEvent>
}

@Singleton
internal class EventHandler @Inject constructor() : EventDispatcher, EventProvider {
    private val _eventFlow = MutableSharedFlow<AuthEvent>(replay = 3)

    override suspend fun dispatch(event: AuthEvent) {
        _eventFlow.emit(event)
    }

    override val eventFlow: SharedFlow<AuthEvent>
        get() = _eventFlow

}

@InstallIn(SingletonComponent::class)
@Module
internal abstract class EventHandlerModule {

    @Binds
    abstract fun bindsToEventDispatcher(impl: EventHandler): EventDispatcher

    @Binds
    abstract fun bindsToEventProvider(impl: EventHandler): EventProvider
}*/
