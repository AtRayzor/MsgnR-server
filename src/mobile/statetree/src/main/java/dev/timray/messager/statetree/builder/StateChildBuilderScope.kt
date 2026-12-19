package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.model.TreeContext
import dev.timray.messager.statetree.model.UpdaterCollectionScope
import kotlin.reflect.KClass

sealed interface StateChildBuilderScope<S : Any> :
    ChildBuilderScope<S>,
    BuilderScope {
    fun addLeafState(builder: LeafStateBuilderScope<S>.() -> Unit)

    fun addLeafState(
        name: Any?,
        builder: LeafStateBuilderScope<S>.() -> Unit,
    )

    fun addCompositeState(builder: CompositeStateBuilderScope<S>.() -> Unit)

    fun addCompositeState(
        name: Any?,
        builder: CompositeStateBuilderScope<S>.() -> Unit,
    )

    fun addUpdater(
        name: Any,
        update: UpdaterCollectionScope<Event, S>.() -> Unit,
        block: UpdaterBuilderScope<Event, S>.() -> Unit,
    )

    fun addUpdater(
        update: UpdaterCollectionScope<Event, S>.() -> Unit,
        block: UpdaterBuilderScope<Event, S>.() -> Unit,
    )

    fun <E : Event> addTypedUpdater(
        name: Any,
        eventKlass: KClass<E>,
        update: UpdaterCollectionScope<E, S>.() -> Unit,
        block: UpdaterBuilderScope<E, S>.() -> Unit,
    )

    fun <E : Event> addTypedUpdater(
        update: UpdaterCollectionScope<E, S>.() -> Unit,
        eventKlass: KClass<E>,
        block: UpdaterBuilderScope<E, S>.() -> Unit,
    )
}

inline fun <reified E : Event, reified S : Any> StateChildBuilderScope<S>.addTypedUpdater(
    noinline update: UpdaterCollectionScope<E, S>.() -> Unit,
    noinline block: UpdaterBuilderScope<E, S>.() -> Unit,
) = addTypedUpdater(eventKlass = E::class, update = update, block = block)

inline fun <reified S : Any, reified E : Event> StateChildBuilderScope<S>.addTypedUpdater(
    name: Any,
    noinline update: UpdaterCollectionScope<E, S>.() -> Unit,
    noinline block: UpdaterBuilderScope<E, S>.() -> Unit,
) = addTypedUpdater(name = name, eventKlass = E::class, update = update, block = block)

internal class StateChildBuilderScopeImpl<S, N, B>(
    val setChild: (BuilderScope) -> Unit,
) : StateChildBuilderScope<S>
    where S : Any, N : State, B : StateChildBuilderScope<S> {
    override fun addLeafState(builder: LeafStateBuilderScope<S>.() -> Unit) = addLeafStateCore(builder)

    override fun addLeafState(
        name: Any?,
        builder: LeafStateBuilderScope<S>.() -> Unit,
    ) = addLeafStateCore(builder, name)

    override fun addCompositeState(builder: CompositeStateBuilderScope<S>.() -> Unit) = addCompositeStateCore(builder)

    override fun addCompositeState(
        name: Any?,
        builder: CompositeStateBuilderScope<S>.() -> Unit,
    ) = addCompositeStateCore(builder, name)

    override fun addUpdater(
        name: Any,
        update: UpdaterCollectionScope<Event, S>.() -> Unit,
        block: UpdaterBuilderScope<Event, S>.() -> Unit,
    ) = addUpdaterCore(builder = block, update = update, name = name)

    override fun addUpdater(
        update: UpdaterCollectionScope<Event, S>.() -> Unit,
        block: UpdaterBuilderScope<Event, S>.() -> Unit,
    ) = addUpdaterCore(builder = block, update = update, name = null)

    override fun <E : Event> addTypedUpdater(
        name: Any,
        eventKlass: KClass<E>,
        update: UpdaterCollectionScope<E, S>.() -> Unit,
        block: UpdaterBuilderScope<E, S>.() -> Unit,
    ) = addTypedUpdaterCore(name = name, eventKlass = eventKlass, update = update, block = block)

    override fun <E : Event> addTypedUpdater(
        update: UpdaterCollectionScope<E, S>.() -> Unit,
        eventKlass: KClass<E>,
        block: UpdaterBuilderScope<E, S>.() -> Unit,
    ) = addTypedUpdaterCore(name = null, update = update, eventKlass = eventKlass, block = block)

    private fun <E : Event> addTypedUpdaterCore(
        name: Any?,
        update: UpdaterCollectionScope<E, S>.() -> Unit,
        eventKlass: KClass<E>,
        block: UpdaterBuilderScope<E, S>.() -> Unit,
    ) {
        EventFilterBuilderScopeImpl<S>(name = null, predicate = { event -> event != null && event::class == eventKlass })
            .apply {
                @Suppress("UNCHECKED_CAST")
                UpdaterBuilderScopeImpl(name = name, updater = update)
                    .apply { block() }
                    .also { scope -> container.setChild(scope as BuilderScopeBase<Node, BuilderScope>) }
            }.also { scope -> setChild(scope) }
    }

    private fun addUpdaterCore(
        builder: UpdaterBuilderScope<Event, S>.() -> Unit,
        update: UpdaterCollectionScope<Event, S>.() -> Unit,
        name: Any?,
    ) {
        UpdaterBuilderScopeImpl(name = name, updater = update)
            .apply { builder() }
            .also { scope -> setChild(scope) }
    }

    private fun addLeafStateCore(
        builder: LeafStateBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        LeafStateBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { scope -> setChild(scope) }
    }

    private fun addCompositeStateCore(
        builder: CompositeStateBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        CompositeStateBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { scope -> setChild(scope) }
    }
}

fun <S : Any> StateChildBuilderScope<S>.addLeafState(name: Any) = addLeafStateWithTickBehavior(name = name) { Status.RUNNING }

fun <S : Any> StateChildBuilderScope<S>.addLeafState() = addLeafStateWithTickBehavior { Status.RUNNING }

fun <S : Any> StateChildBuilderScope<S>.addLeafStateWithTickBehavior(
    name: Any,
    onTicKBehavior: TreeContext<S>.() -> Status,
) = addLeafState(name = name) {
    onTick { onTicKBehavior() }
}

fun <S : Any> StateChildBuilderScope<S>.addLeafStateWithTickBehavior(onTicKBehavior: TreeContext<S>.() -> Status) =
    addLeafState {
        onTick { onTicKBehavior() }
    }
