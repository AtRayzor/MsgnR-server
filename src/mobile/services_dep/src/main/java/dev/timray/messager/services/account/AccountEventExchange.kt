package dev.timray.messager.services.account

import dev.timray.messager.di.AppCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountEventExchange
    @Inject
    constructor(
        @AppCoroutineScope private val scope: CoroutineScope,
    ) : AccountEventDispatcher,
        AccountEventSource {
        private val decorated = DecoratedAccountEventExchange(scope)

        override val eventFlow: Flow<AccountEvent> =
            decorated
                .eventFlow
                .distinctUntilChanged()

        override fun dispatch(event: AccountEvent) = decorated.dispatch(event)
    }

private class DecoratedAccountEventExchange(
    private val scope: CoroutineScope,
) : AccountEventDispatcher,
    AccountEventSource {
    override val eventFlow: Flow<AccountEvent>
        field = MutableSharedFlow(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    override fun dispatch(event: AccountEvent) {
        scope.launch { eventFlow.emit(event) }
    }
}
