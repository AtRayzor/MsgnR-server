package dev.timray.messager.services.state

import android.util.Log
import dev.timray.messager.di.AppCoroutineScope
import dev.timray.messager.services.events.AppEvent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

interface AppStateStore : AppStateProvider {
    fun updateState(updater: (AppState) -> AppState)
}

inline fun <reified S : AppState> AppStateStore.updateStateOfInstance(noinline updater: (S) -> AppState) =
    updateState { current ->
        when (current) {
            is S -> updater(current)
            else -> current
        }
    }

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, binding = binding<AppStateProvider>())
@ContributesBinding(AppScope::class, binding = binding<AppStateStore>())
class AppStateStoreImpl(
    @AppCoroutineScope private val scope: CoroutineScope,
) : AppStateProvider,
    AppStateStore {
    override val stateFlow: Flow<AppState>
        field = MutableStateFlow<AppState>(AppState.Loading())

    override val state: AppState
        get() = stateFlow.value

    init {
        scope.launch {
            stateFlow
                .onEach { state ->
                    Log.d(
                        "AppStateStore",
                        "State: '${state::class}'\nAccountState: '${state.account::class}'\nConnectionState: '${state.connection::class}'",
                    )
                }.launchIn(this)
        }
    }

    override fun updateState(updater: (AppState) -> AppState) {
        stateFlow.update(updater)
    }
}

class UpdateStateScope<S : AppState>(
    val state: S,
    private val runUpdate: ((S) -> AppState) -> Unit,
) {
    fun update(updater: (S) -> AppState) {
        runUpdate(updater)
    }
}

class UpdateStateFromDerivedScope<S : AppState, D : Any>(
    val state: S,
    val derived: D,
    private val runUpdate: ((D) -> AppState) -> Unit,
) {
    fun update(updater: (D) -> AppState) {
        runUpdate(updater)
    }
}

class UpdateStateWithEventScope<S : AppState, E : AppEvent>(
    val state: S,
    val event: E,
    private val runUpdate: ((S) -> AppState) -> Unit,
) {
    fun update(updater: (S) -> AppState) {
        runUpdate(updater)
    }
}

class UpdateStateFromDerivedWithEventScope<S : AppState, D : Any, E : AppEvent>(
    val state: S,
    val derived: D,
    val event: E,
    private val runUpdate: ((D) -> AppState) -> Unit,
) {
    fun update(updater: (D) -> AppState) {
        runUpdate(updater)
    }
}

suspend inline fun <reified S : AppState> AppStateStore.runUpdatableOnState(
    noinline predicate: (S) -> Boolean,
    noinline block: suspend UpdateStateScope<S>.() -> Unit,
) = runOnState<S>(predicate = predicate) { subState ->
    UpdateStateScope(subState) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(current)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState> AppStateStore.runUpdatableOnState(noinline block: suspend UpdateStateScope<S>.() -> Unit) =
    runUpdatableOnState(predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateStore.runUpdatableWithDerived(
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend UpdateStateFromDerivedScope<S, D>.() -> Unit,
) = runWithDerived<S, D>(factory = factory, predicate = predicate) {
    UpdateStateFromDerivedScope(state, derived) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(derived)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateStore.runUpdatableWithDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend UpdateStateFromDerivedWithEventScope<S, D, E>.() -> Unit,
) = runWithDerived<S, D, E>(eventFlow = eventFlow, factory = factory, predicate = predicate) {
    UpdateStateFromDerivedWithEventScope(state, derived, event) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(derived)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateStore.runUpdatableWithDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline block: suspend UpdateStateFromDerivedWithEventScope<S, D, E>.() -> Unit,
) = runUpdatableWithDerived(eventFlow = eventFlow, factory = factory, predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateStore.runUpdatableWithDerived(
    noinline factory: (S) -> D?,
    noinline block: suspend UpdateStateFromDerivedScope<S, D>.() -> Unit,
) = runUpdatableWithDerived<S, D>(factory = factory, predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateStore.onEachUpdatableWithDerived(
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend UpdateStateFromDerivedScope<S, D>.() -> Unit,
) = onEachDerived<S, D>(factory = factory, predicate = predicate) {
    UpdateStateFromDerivedScope(state, derived) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(derived)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateStore.onEachUpdatableWithDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend UpdateStateFromDerivedWithEventScope<S, D, E>.() -> Unit,
) = onEachDerived<S, D, E>(eventFlow = eventFlow, factory = factory, predicate = predicate) {
    UpdateStateFromDerivedWithEventScope(state, derived, event) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(derived)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateStore.onEachUpdatableWithDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline block: suspend UpdateStateFromDerivedWithEventScope<S, D, E>.() -> Unit,
) = onEachUpdatableWithDerived(
    eventFlow = eventFlow,
    predicate = { true },
    factory = factory,
    block = block,
)

suspend inline fun <reified S : AppState, reified D : Any> AppStateStore.onEachUpdatableWithDerived(
    noinline factory: (S) -> D?,
    noinline block: suspend UpdateStateFromDerivedScope<S, D>.() -> Unit,
) = onEachUpdatableWithDerived<S, D>(factory = factory, predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateStore.onEachUpdatableState(
    eventFlow: Flow<E>,
    noinline predicate: (S) -> Boolean,
    noinline block: suspend UpdateStateWithEventScope<S, E>.() -> Unit,
) = onEachState<S, E>(eventFlow = eventFlow, predicate = predicate) {
    UpdateStateWithEventScope(state, event) { updater ->
        updateState { current ->
            when (current) {
                is S -> updater(current)
                else -> current
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState> AppStateStore.onEachUpdatableState(
    noinline predicate: (S) -> Boolean,
    noinline block: suspend UpdateStateScope<S>.() -> Unit,
) = onEachState<S>(predicate = predicate) { state ->
    UpdateStateScope(state) { updater ->
        updateState { state ->
            when (state) {
                is S -> updater(state)
                else -> state
            }
        }
    }.apply { block() }
}

suspend inline fun <reified S : AppState> AppStateStore.onEachUpdatableState(noinline block: suspend UpdateStateScope<S>.() -> Unit) =
    onEachUpdatableState<S>(predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateStore.onEachUpdatableState(
    eventFlow: Flow<E>,
    noinline block: suspend UpdateStateWithEventScope<S, E>.() -> Unit,
) = onEachUpdatableState<S, E>(eventFlow = eventFlow, predicate = { true }, block = block)
