package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.ContinueRepeating
import dev.timray.messager.statetree.model.ControlNode
import dev.timray.messager.statetree.model.DecoratorNode
import dev.timray.messager.statetree.model.Deriver
import dev.timray.messager.statetree.model.DeriverImpl
import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.EventFilter
import dev.timray.messager.statetree.model.EventFilterImpl
import dev.timray.messager.statetree.model.Failer
import dev.timray.messager.statetree.model.Inverter
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.RepeatStarted
import dev.timray.messager.statetree.model.Repeater
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.StateFilter
import dev.timray.messager.statetree.model.StateFilterImpl
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.model.SubStateFilter
import dev.timray.messager.statetree.model.SubStateFilterImpl
import dev.timray.messager.statetree.model.Succeeder
import kotlin.reflect.KClass

sealed interface RepeaterBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S> {
    fun startOnFailure()

    fun startOnSuccess()

    fun startOnRunning()

    fun startWhenNotFailure()

    fun startWhenNotSuccess()

    fun startWhenNotRunning()

    fun repeatUntilCount(n: Int)

    fun repeatUntilStatus(status: Status)

    fun repeatUntilFailure()

    fun repeatUntilSuccess()

    fun repeatUntilRunning()

    fun repeatUntilNotStatus(status: Status)

    fun repeatUntilNotFailure()

    fun repeatUntilNotSuccess()

    fun repeatUntilNotRunning()
}

@Suppress("UNCHECKED_CAST")
internal class RepeaterBuilderScopeImpl<S : Any>(
    name: Any?,
    var container: SetChildContainer<Node> = SetChildContainer(),
    private val decoratorChildBuilder: DecoratorChildBuilderScopeImpl<S> =
        DecoratorChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val controlNodeChildBuilder: ControlNodeChildBuilderScopeImpl<S, ControlNode, ControlNodeChildBuilderScope<S>> =
        ControlNodeChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val stateChildBuilder: StateChildBuilderScopeImpl<S, State, RepeaterBuilderScopeImpl<S>> =
        StateChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
) : DecoratorBuilderScopeBase<S, Repeater>(name),
    RepeaterBuilderScope<S>,
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateChildBuilder {
    private var startOn: RepeatStarted = RepeatStarted.ALWAYS

    private var repeatUntil: ContinueRepeating = ContinueRepeating.UntilCount()

    init {
        container.setChild = { childBuilder ->
            child = childBuilder
        }
    }

    override fun startOnFailure() = started(RepeatStarted.ON_FAILURE)

    override fun startOnSuccess() = started(RepeatStarted.ON_SUCCESS)

    override fun startOnRunning() = started(RepeatStarted.ON_RUNNING)

    override fun startWhenNotFailure() = started(RepeatStarted.ON_NOT_FAILURE)

    override fun startWhenNotSuccess() = started(RepeatStarted.ON_NOT_SUCCESS)

    override fun startWhenNotRunning() = started(RepeatStarted.ON_NOT_RUNNING)

    override fun repeatUntilCount(n: Int) = continueUntil(ContinueRepeating.UntilCount(n))

    override fun repeatUntilStatus(status: Status) = continueUntil(ContinueRepeating.UntilStatus(status))

    override fun repeatUntilFailure() = repeatUntilStatus(Status.FAILURE)

    override fun repeatUntilSuccess() = repeatUntilStatus(Status.SUCCESS)

    override fun repeatUntilRunning() = repeatUntilStatus(Status.SUCCESS)

    override fun repeatUntilNotStatus(status: Status) = continueUntil(ContinueRepeating.UntilNotStatus(status))

    override fun repeatUntilNotFailure() = repeatUntilNotStatus(Status.FAILURE)

    override fun repeatUntilNotSuccess() = repeatUntilNotStatus(Status.SUCCESS)

    override fun repeatUntilNotRunning() = repeatUntilNotStatus(Status.SUCCESS)

    private fun continueUntil(until: ContinueRepeating) {
        repeatUntil = until
    }

    private fun started(started: RepeatStarted) {
        startOn = started
    }

    override fun build(): Repeater {
        val childNode =
            child?.build()
                ?: error("No child node was set.")

        return Repeater(name = name, started = startOn, continueRepeating = repeatUntil, child = childNode)
    }
}

@Suppress("UNCHECKED_CAST")
internal sealed class SimpleDecorateBuilderScope<S, N, B>(
    name: Any?,
    internal val factory: (Any?, Node) -> N,
    internal val container: SetChildContainer<Node> = SetChildContainer(),
    protected val decoratorChildBuilder: DecoratorChildBuilderScopeImpl<S> =
        DecoratorChildBuilderScopeImpl { scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        },
    protected val controlNodeChildBuilder: ControlNodeChildBuilderScopeImpl<S, ControlNode, ControlNodeChildBuilderScope<S>> =
        ControlNodeChildBuilderScopeImpl { scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        },
    protected val stateChildBuilder: StateChildBuilderScopeImpl<S, State, InverterBuilderScopeImpl<S>> =
        StateChildBuilderScopeImpl { scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        },
) : DecoratorBuilderScopeBase<S, N>(name),
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateChildBuilder
    where S : Any, N : DecoratorNode, B : SimpleDecorateBuilderScope<S, N, B> {
    private val setChildLock = Any()
    private val buildLock = Any()

    init {
        container.setChild = { childBuilder ->
            synchronized(setChildLock) { child = childBuilder }
        }
    }

    override fun build(): N =
        synchronized(buildLock) {
            child?.build()?.let { childNode ->
                return factory(name, childNode)
            } ?: if (name != null) {
                error("Np child was set for decorator node '$name' with type ${this::class.simpleName}'.")
            } else {
                error(
                    "No child was set for a decorator node of type '${this::class.simpleName}," +
                        " but one is required.",
                )
            }
        }
}

sealed interface InverterBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

sealed interface SucceederBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

@Suppress("UNCHECKED_CAST")
internal class InverterBuilderScopeImpl<S : Any>(
    name: Any?,
) : SimpleDecorateBuilderScope<S, Inverter, InverterBuilderScopeImpl<S>>(name, factory = { n, c -> Inverter(n, c) }),
    InverterBuilderScope<S>

@Suppress("UNCHECKED_CAST")
internal class SucceederBuilderScopeImpl<S : Any>(
    name: Any?,
) : SimpleDecorateBuilderScope<S, Succeeder, SucceederBuilderScopeImpl<S>>(name, { n, c -> Succeeder(n, c) }),
    SucceederBuilderScope<S>

sealed interface FailerBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

@Suppress("UNCHECKED_CAST")
internal class FailerBuilderScopeImpl<S : Any>(
    name: Any?,
) : SimpleDecorateBuilderScope<S, Failer, FailerBuilderScopeImpl<S>>(name = name, factory = { n, c -> Failer(n, c) }),
    FailerBuilderScope<S>

sealed interface StateFilterBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal class StateFilterBuilderScopeImpl<S : Any>(
    name: Any?,
    predicate: ((S) -> Boolean),
) : SimpleDecorateBuilderScope<S, StateFilter<S>, StateFilterBuilderScopeImpl<S>>(
        name = name,
        factory = { n, c -> StateFilterImpl(name = n, child = c, predicate) },
    ),
    StateFilterBuilderScope<S>

sealed interface EventFilterBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal class EventFilterBuilderScopeImpl<S : Any>(
    name: Any?,
    predicate: ((Event?) -> Boolean),
) : SimpleDecorateBuilderScope<S, EventFilter, EventFilterBuilderScopeImpl<S>>(
        name = name,
        factory = { n, c -> EventFilterImpl(name = n, child = c, predicate = predicate) },
    ),
    EventFilterBuilderScope<S>

sealed interface SubStateFilterBuilderScope<S : Any> :
    DecoratorBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal class SubStateBuilderScopeImpl<S : Any>(
    name: Any?,
    klass: KClass<S>,
    predicate: ((S) -> Boolean)?,
) : SimpleDecorateBuilderScope<S, SubStateFilter<S>, SubStateBuilderScopeImpl<S>>(
        name = name,
        factory = { n, c -> SubStateFilterImpl(name = n, child = c, klass, predicate) },
    ),
    SubStateFilterBuilderScope<S>

sealed interface DeriverBuilderScope<D : Any> :
    DecoratorBuilderScope<D>,
    DecoratorChildBuilderScope<D>,
    ControlNodeChildBuilderScope<D>,
    StateChildBuilderScope<D>

internal class DeriverBuilderScopeImpl<S : Any, D : Any>(
    name: Any?,
    deriver: (S) -> D,
    updater: (S, D) -> S,
) : SimpleDecorateBuilderScope<D, Deriver<D>, DeriverBuilderScopeImpl<S, D>>(name = name, factory = { n, c ->
        DeriverImpl(n, c, deriver, updater)
    }),
    DeriverBuilderScope<D>

internal class DeriverBuilderScopeBridge<S : Any, D : Any>(
    name: Any?,
    impl: DeriverBuilderScopeImpl<S, D>,
) : SimpleDecorateBuilderScope<S, Deriver<D>, DeriverBuilderScopeBridge<S, D>>(
        name = name,
        factory = { n, c ->
            impl.factory(n, c)
        },
    ) {
    private val syncLock = Any()

    init {
        child =
            synchronized(syncLock) { impl.child ?: error("The child is null.") }
    }
}
