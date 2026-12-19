package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.UpdaterCollectionScope

fun <S : Any> controlNodesBuilder(block: ControlNodeChildBuilderScope<S>.() -> Unit): ControlNodeChildBuilderScope<S>.() -> Unit = block

fun <S : Any> decoratorNodesBuilder(block: DecoratorChildBuilderScope<S>.() -> Unit): DecoratorChildBuilderScope<S>.() -> Unit = block

fun <S : Any> stateNodesBuilder(block: StateChildBuilderScope<S>.() -> Unit): StateChildBuilderScope<S>.() -> Unit = block

fun <S : Any> decoratorComposer(
    wrapper: DecoratorChildBuilderScope<S>.(DecoratorBuilderScope<S>.() -> Unit) -> Unit,
): DecoratorChildBuilderScope<S>.(DecoratorBuilderScope<S>.() -> Unit) -> Unit = wrapper

inline fun <reified S : Any> StateChildBuilderScope<S>.createUpdater(
    noinline updater: UpdaterCollectionScope<Event, S>.() -> Unit,
): (UpdaterBuilderScope<Event, S>.() -> Unit) -> Unit = createTypedUpdater<Event, S>(updater)

inline fun <reified E : Event, reified S : Any> StateChildBuilderScope<S>.createTypedUpdater(
    noinline updater: UpdaterCollectionScope<E, S>.() -> Unit,
): (UpdaterBuilderScope<E, S>.() -> Unit) -> Unit =
    (
        { block ->
            addTypedUpdater<E, S>(update = updater) {
                block()
            }
        }
    )

inline fun <reified S : Any> updaterBuilder(
    noinline block: StateChildBuilderScope<S>.(UpdaterBuilderScope<Event, S>.() -> Unit) -> Unit,
): StateChildBuilderScope<S>.(UpdaterBuilderScope<Event, S>.() -> Unit) -> Unit = block

inline fun <reified E : Event, reified S : Any> typedUpdaterBuilder(
    noinline block: StateChildBuilderScope<S>.(UpdaterBuilderScope<E, S>.() -> Unit) -> Unit,
): StateChildBuilderScope<S>.(UpdaterBuilderScope<E, S>.() -> Unit) -> Unit = block
