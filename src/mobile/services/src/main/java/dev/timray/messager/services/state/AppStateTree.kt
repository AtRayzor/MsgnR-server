package dev.timray.messager.services.state

import dev.timray.messager.services.events.AppEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.milliseconds

private const val SUBSCRIPTION_ID = "APP_STATE_TREE"

interface AppStateProvider {
    val stateFlow: Flow<AppState>

    val state: AppState
}

data class DerivedStateScope<S : AppState, D : Any>(
    val state: S,
    val derived: D,
)

data class StateWithEventScope<S : AppState, E : AppEvent>(
    val state: S,
    val event: E,
)

data class DerivedStateWithEventScope<S : AppState, D : Any, E : AppEvent>(
    val state: S,
    val derived: D,
    val event: E,
)

suspend fun <S : AppState> AppStateProvider.waitForState(
    klass: KClass<S>,
    predicate: (S) -> Boolean,
): S = stateFlow.filterIsInstance(klass).first(predicate)

suspend inline fun <reified S : AppState> AppStateProvider.waitForState(
    noinline predicate: (S) -> Boolean,
): S = waitForState(S::class, predicate)

suspend inline fun <reified S : AppState> AppStateProvider.waitForState(): S =
    waitForState(predicate = {
        true
    })

suspend inline fun <reified S : AppState, reified D : Any> AppStateProvider.waitForDerived(
    noinline factory: (S) -> D?,
): D = createDerivedFlow(klass = S::class, factory = factory, predicate = { true }).first().derived

suspend fun <S : AppState> AppStateProvider.runOnState(
    klass: KClass<S>,
    predicate: (S) -> Boolean,
    block: suspend (S) -> Unit,
) = block(waitForState(klass, predicate))

suspend inline fun <reified S : AppState> AppStateProvider.runOnState(
    noinline predicate: (S) -> Boolean,
    noinline block: suspend (S) -> Unit,
) = runOnState(S::class, predicate, block)

@OptIn(ExperimentalCoroutinesApi::class)
suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateProvider.runOnState(
    eventFlow: Flow<E>,
    noinline predicate: (S) -> Boolean,
    noinline block: suspend StateWithEventScope<S, E>.() -> Unit,
) = createStateFlowWithEvent(klass = S::class, eventFlow = eventFlow, predicate = predicate)
    .first()
    .let { scope -> with(scope) { block() } }

suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateProvider.runOnState(
    eventFlow: Flow<E>,
    noinline block: suspend StateWithEventScope<S, E>.() -> Unit,
) = runOnState<S, E>(eventFlow = eventFlow, predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateProvider.runWithDerived(
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend DerivedStateScope<S, D>.() -> Unit,
) = coroutineScope {
    createDerivedFlow(klass = S::class, factory = factory, predicate = predicate)
        .onEach { scope -> with(scope) { block() } }
        .launchIn(this)
}

suspend inline fun <reified S : AppState, reified D : Any> AppStateProvider.runWithDerived(
    noinline factory: (S) -> D?,
    noinline block: suspend DerivedStateScope<S, D>.() -> Unit,
) = runWithDerived<S, D>(factory = factory, predicate = { true }, block = block)

suspend inline fun <reified S : AppState> AppStateProvider.runOnState(
    noinline block: suspend (S) -> Unit,
) = runOnState(S::class, predicate = { true }, block)

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateProvider.runWithDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend DerivedStateWithEventScope<S, D, E>.() -> Unit,
) = createDerivedFlowWithEvent(
    klass = S::class,
    eventFlow = eventFlow,
    factory = factory,
    predicate = predicate,
).first()
    .let { scope -> with(scope) { block() } }

suspend fun <S : AppState> AppStateProvider.onEachState(
    klass: KClass<S>,
    predicate: (S) -> Boolean,
    block: suspend (S) -> Unit,
) = coroutineScope {
    createStateFlow(klass = klass, predicate = predicate)
        .onEach { state -> block(state) }
        .launchIn(this)
}

suspend fun <S : AppState, E : AppEvent> AppStateProvider.onEachState(
    klass: KClass<S>,
    eventFlow: Flow<E>,
    predicate: (S) -> Boolean,
    block: suspend StateWithEventScope<S, E>.() -> Unit,
) = coroutineScope {
    createStateFlowWithEvent(klass = klass, eventFlow = eventFlow, predicate = predicate)
        .onEach { scope -> with(scope) { block() } }
        .launchIn(this)
}

suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateProvider.onEachState(
    eventFlow: Flow<E>,
    noinline predicate: (S) -> Boolean,
    noinline block: suspend StateWithEventScope<S, E>.() -> Unit,
) = onEachState(klass = S::class, eventFlow = eventFlow, predicate = predicate, block = block)

suspend inline fun <reified S : AppState, reified E : AppEvent> AppStateProvider.onEachState(
    eventFlow: Flow<E>,
    noinline block: suspend StateWithEventScope<S, E>.() -> Unit,
) = onEachState(eventFlow = eventFlow, predicate = { true }, block = block)

suspend fun <S : AppState, E : AppEvent> AppStateProvider.onEachState(
    klass: KClass<S>,
    eventFlow: Flow<E>,
    block: suspend StateWithEventScope<S, E>.() -> Unit,
) = onEachState(klass = klass, eventFlow = eventFlow, predicate = { true }, block = block)

suspend inline fun <reified S : AppState> AppStateProvider.onEachState(
    noinline predicate: (S) -> Boolean,
    noinline block: suspend (S) -> Unit,
) = onEachState(S::class, predicate, block)

suspend inline fun <reified S : AppState> AppStateProvider.onEachState(
    noinline block: suspend (S) -> Unit,
) = onEachState(S::class, predicate = { true }, block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateProvider.onEachDerived(
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend DerivedStateScope<S, D>.() -> Unit,
) {
    coroutineScope {
        createDerivedFlow(klass = S::class, factory = factory, predicate = predicate)
            .onEach { scope -> with(scope) { block() } }
            .launchIn(this)
    }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateProvider.onEachDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline predicate: (D) -> Boolean,
    noinline block: suspend DerivedStateWithEventScope<S, D, E>.() -> Unit,
) {
    coroutineScope {
        createDerivedFlowWithEvent(
            klass = S::class,
            eventFlow = eventFlow,
            factory = factory,
            predicate = predicate,
        ).onEach { scope -> with(scope) { block() } }
            .launchIn(this)
    }
}

suspend inline fun <reified S : AppState, reified D : Any, E : AppEvent> AppStateProvider.onEachDerived(
    eventFlow: Flow<E>,
    noinline factory: (S) -> D?,
    noinline block: suspend DerivedStateWithEventScope<S, D, E>.() -> Unit,
) = onEachDerived(eventFlow = eventFlow, factory = factory, predicate = { true }, block = block)

suspend inline fun <reified S : AppState, reified D : Any> AppStateProvider.onEachDerived(
    noinline factory: (S) -> D?,
    noinline block: suspend DerivedStateScope<S, D>.() -> Unit,
) = onEachDerived<S, D>(factory = factory, predicate = { true }, block = block)

private fun <S : AppState> AppStateProvider.createStateFlow(
    klass: KClass<S>,
    predicate: (S) -> Boolean,
) = stateFlow
    .filterIsInstance(klass)
    .filter { state -> predicate(state) }
    .distinctUntilChanged()

@OptIn(FlowPreview::class)
fun <S : AppState, D : Any> AppStateProvider.createDerivedFlow(
    klass: KClass<S>,
    factory: (S) -> D?,
    predicate: (D) -> Boolean,
) = stateFlow
    .filterIsInstance(klass)
    .mapNotNull { state ->
        factory(state).let { derived ->
            if (derived != null) DerivedStateScope(state, derived) else null
        }
    }.filter { scope -> predicate(scope.derived) }
    .debounce(50.milliseconds)
    .distinctUntilChanged()

@OptIn(FlowPreview::class)
fun <S : AppState, D : Any, E : AppEvent> AppStateProvider.createDerivedFlowWithEvent(
    klass: KClass<S>,
    eventFlow: Flow<E>,
    factory: (S) -> D?,
    predicate: (D) -> Boolean,
) = stateFlow
    .filterIsInstance(klass)
    .combine(eventFlow) { state, event ->
        factory(state)?.let { derived ->
            DerivedStateWithEventScope(state, derived, event)
        }
    }.filterNotNull()
    .filter { scope -> predicate(scope.derived) }
    .debounce(50.milliseconds)
    .distinctUntilChanged()

@OptIn(FlowPreview::class)
fun <S : AppState, E : AppEvent> AppStateProvider.createStateFlowWithEvent(
    klass: KClass<S>,
    eventFlow: Flow<E>,
    predicate: (S) -> Boolean,
) = stateFlow
    .filterIsInstance(klass)
    .combine(eventFlow) { state, event -> StateWithEventScope(state, event) }
    .filter { scope -> predicate(scope.state) }
    .debounce(50.milliseconds)
    .distinctUntilChanged()
