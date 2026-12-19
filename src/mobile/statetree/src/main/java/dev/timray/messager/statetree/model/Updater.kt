package dev.timray.messager.statetree.model

import co.touchlab.kermit.Logger
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitCancellation
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf

sealed class Updater<S : Any>(
    name: Any?,
    child: Node,
    defaultExitStatus: BinaryStatus = BinaryStatus.SUCCESS,
) : CompositeState(
        name,
        child,
        defaultExitStatus,
    )

sealed interface EventSelection<E : Event?>

sealed interface StateSelector<E : Event?, Sub : Any>

sealed interface Update<E : Event?, Sub : Any>

internal sealed interface UpdateBuilder {
    data class WithEvent<E : Event>(
        val eventPredicate: (E) -> Boolean,
    ) : UpdateBuilder,
        EventSelection<E>

    data class WithEventWithState<E : Event, Sub : Any>(
        val eventPredicate: (E) -> Boolean,
        val subPredicate: (Sub) -> Boolean,
    ) : UpdateBuilder,
        StateSelector<E, Sub>

    sealed interface Executable : UpdateBuilder

    data class EventDrivenStateUpdate<E : Event, Sub : Any>(
        val eventPredicate: (E) -> Boolean,
        val subPredicate: ((Sub) -> Boolean)? = null,
        val updater: DoEventDrivenUpdateScope<E, Sub>.() -> Any,
    ) : Update<E, Sub>,
        Executable

    data class StateDrivenStateUpdate<Sub : Any>(
        val subPredicate: ((Sub) -> Boolean),
        val updater: DoStateDrivenUpdateScope<Sub>.() -> Any,
    ) : Executable

    data class DerivedInputStateUpdate<S : Any, D : Any>(
        val factory: (S) -> D,
        val derivedPredicate: ((D) -> Boolean),
        val updater: DoDerivedInputUpdateScope<S, D>.() -> S,
    ) : Executable
}

class DoDerivedInputUpdateScope<out S : Any, D : Any> internal constructor(
    val state: S,
    val derived: D,
)

class DoStateDrivenUpdateScope<out S : Any> internal constructor(
    val state: S,
)

class DoEventDrivenUpdateScope<out E : Event?, out S : Any> internal constructor(
    val state: S,
    val event: E,
)

class UpdaterScope<E : Event, S : Any> internal constructor(
    private val eventSelection: UpdateBuilder.WithEvent<E>,
) {
    internal var builder: UpdateBuilder.EventDrivenStateUpdate<E, S>? = null
        private set

    fun <Sub : S> withState(
        stateKlass: KClass<Sub>,
        predicate: (Sub) -> Boolean,
    ): StateSelector<E, Sub> =
        UpdateBuilder.WithEventWithState(
            eventPredicate = eventSelection.eventPredicate,
            subPredicate = { state -> state::class.isSubclassOf(stateKlass) && predicate(state) },
        )

    inline fun <reified Sub : S> withState(noinline predicate: (Sub) -> Boolean) =
        withState(stateKlass = Sub::class, predicate = predicate)

    inline fun <reified Sub : S> withState() =
        withState(stateKlass = Sub::class, predicate = { true })

    fun <R : S> update(updater: DoEventDrivenUpdateScope<E, S>.() -> R) {
        builder =
            UpdateBuilder.EventDrivenStateUpdate(
                eventPredicate = eventSelection.eventPredicate,
                updater = updater,
            )
    }

    @Suppress("UNCHECKED_CAST")
    infix fun <Sub : S> StateSelector<E, Sub>.update(
        updater: DoEventDrivenUpdateScope<E, Sub>.() -> S,
    ) {
        builder =
            (this as UpdateBuilder.WithEventWithState<E, Sub>)
                .subPredicate
                .let { predicate ->
                    UpdateBuilder.EventDrivenStateUpdate(
                        eventPredicate = eventSelection.eventPredicate,
                        subPredicate = { state -> predicate(state as Sub) },
                        updater = {
                            with(this as DoEventDrivenUpdateScope<E, Sub>) { updater() }
                        },
                    )
                }
    }
}

class UpdaterCollectionScope<E : Event, S : Any> internal constructor() {
    private val log = Logger.withTag("UpdaterNode")
    internal val builders = mutableListOf<UpdateBuilder.Executable>()

    fun <EE : E> onEvent(
        eventKlass: KClass<EE>,
        eventPredicate: (EE) -> Boolean,
        block: UpdaterScope<EE, S>.() -> Unit,
    ) {
        UpdateBuilder
            .WithEvent<EE>(eventPredicate = { event ->
                log.d("Checking if event is of type ${eventKlass.simpleName}.")
                (event::class.isSubclassOf(eventKlass) && eventPredicate(event))
                    .also { result ->
                        if (result) {
                            log.d(
                                "Yes. The type ${event::class.simpleName} is a subtype of ${eventKlass.simpleName}",
                            )
                        } else {
                            log.d(
                                "Not. The type ${event::class.simpleName} is NOT a subtype of ${eventKlass.simpleName}",
                            )
                        }
                    }
            })
            .let { updateBuilder ->
                UpdaterScope<EE, S>(updateBuilder)
            }.apply {
                block()
                builders.add(this.builder as UpdateBuilder.EventDrivenStateUpdate)
            }
    }

    fun <EE : E> onEvent(
        targetEvent: EE,
        eventPredicate: (EE) -> Boolean,
        block: UpdaterScope<EE, S>.() -> Unit,
    ) {
        UpdateBuilder
            .WithEvent<EE>(eventPredicate = { event ->
                event == targetEvent && eventPredicate(event)
            })
            .let { updateBuilder ->
                UpdaterScope<EE, S>(updateBuilder)
            }.apply {
                block()
                builders.add(this.builder as UpdateBuilder.EventDrivenStateUpdate)
            }
    }

    fun <EE : E> onEvent(
        targetEvent: EE,
        block: UpdaterScope<EE, S>.() -> Unit,
    ) = onEvent(targetEvent = targetEvent, eventPredicate = { true }, block = block)

    inline fun <reified EE : E> onEvent(
        noinline eventPredicate: (EE) -> Boolean,
        noinline block: UpdaterScope<EE, S>.() -> Unit,
    ) = onEvent(
        eventKlass = EE::class,
        eventPredicate = eventPredicate,
        block = block,
    )

    inline fun <reified EE : E> onEvent(noinline block: UpdaterScope<EE, S>.() -> Unit) =
        onEvent(
            eventKlass = EE::class,
            eventPredicate = { true },
            block = block,
        )

    fun <EE : E> updateOnEvent(
        targetEvent: EE,
        updater: DoEventDrivenUpdateScope<EE, S>.() -> S,
    ) = onEvent(targetEvent = targetEvent) {
        update(updater)
    }

    inline fun <reified EE : E> updateOnEvent(
        noinline updater: DoEventDrivenUpdateScope<EE, S>.() -> S,
    ) = onEvent<EE> {
        update(updater)
    }

    fun <Sub : S> fromState(
        stateKlass: KClass<Sub>,
        predicate: (S) -> Boolean,
        block: DoStateDrivenUpdateScope<Sub>.() -> S,
    ) {
        builders.add(
            UpdateBuilder.StateDrivenStateUpdate(
                subPredicate = { state -> state::class == stateKlass && predicate(state) },
                updater = block,
            ),
        )
    }

    inline fun <reified Sub : S> fromState(
        noinline predicate: (S) -> Boolean,
        noinline block: DoStateDrivenUpdateScope<Sub>.() -> S,
    ) = fromState(stateKlass = Sub::class, predicate = predicate, block = block)

    inline fun <reified Sub : S> fromState(noinline block: DoStateDrivenUpdateScope<Sub>.() -> S) =
        fromState(stateKlass = Sub::class, predicate = { true }, block = block)

    fun <D : Any> fromDerived(
        derivedKlass: KClass<D>,
        factory: (S) -> D,
        predicate: (D) -> Boolean,
        block: DoDerivedInputUpdateScope<S, D>.() -> S,
    ) {
        builders.add(
            UpdateBuilder.DerivedInputStateUpdate<S, D>(
                factory = factory,
                derivedPredicate = { derived ->
                    derived::class.isSubclassOf(derivedKlass) &&
                        predicate(derived)
                },
                updater = block,
            ),
        )
    }

    inline fun <reified D : Any> fromDerived(
        noinline factory: (S) -> D,
        noinline predicate: (D) -> Boolean,
        noinline block: DoDerivedInputUpdateScope<S, D>.() -> S,
    ) = fromDerived(
        derivedKlass = D::class,
        factory = factory,
        predicate = predicate,
        block = block,
    )

    inline fun <reified D : Any> fromDerived(
        noinline factory: (S) -> D,
        noinline block: DoDerivedInputUpdateScope<S, D>.() -> S,
    ) = fromDerived(derivedKlass = D::class, factory = factory, predicate = { true }, block = block)
}

internal class UpdaterImpl<E : Event, S : Any>(
    name: Any?,
    child: Node,
    private val handler: UpdaterCollectionScope<E, S>.() -> Unit,
) : Updater<S>(name, child) {
    context(context: CompositeStateTickContext<Any>)
    override suspend fun onTick(): Status =
        when (child.asBase().tick()) {
            Status.FAILURE -> Status.FAILURE
            else -> Status.RUNNING
        }

    context(context: TreeContextBase)
    override fun onEnter() {
        // handleUpdates(context.event)
    }

    context(context: TreeContextBase)
    override fun onExit(): CompletionStatus {
        // handleUpdates(context.event)

        return CompletionStatus.DEFAULT
    }

    context(context: TreeContextBase)
    override fun onAfterTick() {
        handleUpdates(context.event)
    }

    context(context: TreeContextBase)
    override fun doActivity(): Deferred<CompletionStatus> =
        context.asInternal().coroutineScope.async {
            /*context
                .asInternal()
                .eventFlow
                .collect { event ->
                    handleUpdates(event)
                }*/

            awaitCancellation()
        }

    context(context: TreeContextBase)
    private fun shouldUpdate(event: Event?) =
        context.asInternal().let { context ->
            event == StateChangedEvent ||
                context.transitionStatus != TransitionStatus.NONE
        }

    context(context: TreeContextBase)
    private fun handleUpdates(event: Event?) {
        @Suppress("UNCHECKED_CAST")
        (context as InternalGenericTreeContext<S>).updateState { state ->
            UpdaterCollectionScope<E, S>()
                .apply { handler() }
                .let { scope ->
                    val selectedBuilder =
                        scope.builders.firstOrNull { builder ->
                            when (builder) {
                                is UpdateBuilder.EventDrivenStateUpdate<*, *> if event !is InternalEvent -> {
                                    (builder as UpdateBuilder.EventDrivenStateUpdate<E, S>)
                                        .let { builder ->
                                            event != null && (
                                                builder.eventPredicate(event as E) && (
                                                    builder.subPredicate.let { predicate ->
                                                        predicate == null || predicate(state)
                                                    }
                                                )
                                            )
                                        }
                                }

                                is UpdateBuilder.DerivedInputStateUpdate<*, *> if shouldUpdate(
                                    event,
                                ) -> {
                                    (builder as UpdateBuilder.DerivedInputStateUpdate<S, Any>)
                                        .factory
                                        .let { factory ->
                                            builder.derivedPredicate(factory(state))
                                        }
                                }

                                is UpdateBuilder.StateDrivenStateUpdate<*> if shouldUpdate(
                                    event,
                                ) -> {
                                    (builder as UpdateBuilder.StateDrivenStateUpdate<S>)
                                        .subPredicate(state)
                                }

                                else -> {
                                    false
                                }
                            }
                        } ?: return@let state

                    when (selectedBuilder) {
                        is UpdateBuilder.DerivedInputStateUpdate<*, *> -> {
                            (selectedBuilder as UpdateBuilder.DerivedInputStateUpdate<S, Any>)
                                .let { builder ->
                                    builder.updater.let { updater ->
                                        DoDerivedInputUpdateScope(
                                            state = state,
                                            derived = builder.factory(state),
                                        ).run { updater() }
                                    }
                                }
                        }

                        is UpdateBuilder.EventDrivenStateUpdate<*, *> -> {
                            (selectedBuilder as UpdateBuilder.EventDrivenStateUpdate<E, S>)
                                .let { builder ->
                                    builder.updater.let { updater ->
                                        DoEventDrivenUpdateScope(state = state, event = event as E)
                                            .run { updater() }
                                    }
                                }
                        }

                        is UpdateBuilder.StateDrivenStateUpdate<*> -> {
                            (selectedBuilder as UpdateBuilder.StateDrivenStateUpdate<S>)
                                .let { builder ->
                                    builder.updater.let { updater ->
                                        DoStateDrivenUpdateScope(state = state)
                                            .run { updater() }
                                    }
                                }
                        }
                    } as S
                }
        }
    }
}
