package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.BinaryStatus
import dev.timray.messager.statetree.model.ControlNode
import dev.timray.messager.statetree.model.Fallback
import dev.timray.messager.statetree.model.InternalFallback
import dev.timray.messager.statetree.model.InternalParallel
import dev.timray.messager.statetree.model.InternalParallelAll
import dev.timray.messager.statetree.model.InternalSequence
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.Parallel
import dev.timray.messager.statetree.model.ParallelAll
import dev.timray.messager.statetree.model.Sequence
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.TreeContext

sealed interface ControlNodeBuilderScope<S : Any> :
    BuilderScope,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S> {
    fun addCondition(onTick: TreeContext<S>.() -> BinaryStatus)
}

internal sealed class ControlNodeBuilderScopeBase<S, N, B>(
    name: Any?,
    private val container: SetChildContainer<Node> = SetChildContainer(),
    private val decoratorChildBuilder: DecoratorChildBuilderScopeImpl<S> =
        DecoratorChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val controlNodeChildBuilder: ControlNodeChildBuilderScopeImpl<S, ControlNode, ControlNodeChildBuilderScope<S>> =
        ControlNodeChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val stateChildBuilder: StateChildBuilderScopeImpl<S, State, StateChildBuilderScope<S>> =
        StateChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
) : BuilderScopeBase<N, B>(name),
    ControlNodeBuilderScope<S>,
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateChildBuilder
    where S : Any, N : ControlNode, B : ControlNodeBuilderScope<S> {
    protected val nodeBuilders = mutableListOf<BuilderScopeBase<Node, BuilderScope>>()

    init {
        container.setChild = { builder ->
            nodeBuilders.add(builder)
        }
    }

    override fun addCondition(onTick: TreeContext<S>.() -> BinaryStatus) {
    }

    protected fun buildChildren() = nodeBuilders.map { builder -> builder.build() }
}

sealed interface SequenceBuilderScope<S : Any> : ControlNodeBuilderScope<S>

internal class SequenceBuilderScopeImpl<S : Any>(
    name: Any?,
) : ControlNodeBuilderScopeBase<S, Sequence, SequenceBuilderScope<S>>(name),
    SequenceBuilderScope<S> {
    override fun build(): Sequence = InternalSequence(name = name, children = buildChildren())
}

sealed interface FallbackBuilderScope<S : Any> : ControlNodeBuilderScope<S>

internal class FallbackBuilderScopeImpl<S : Any>(
    name: Any?,
) : ControlNodeBuilderScopeBase<S, Fallback, SequenceBuilderScope<S>>(name),
    FallbackBuilderScope<S> {
    override fun build(): Fallback = InternalFallback(name = name, children = buildChildren())
}

sealed interface ParallelBuilderScope<S : Any> : ControlNodeBuilderScope<S>

internal class ParallelBuilderScopeImpl<S : Any>(
    name: Any?,
) : ControlNodeBuilderScopeBase<S, Parallel, SequenceBuilderScope<S>>(name),
    ParallelBuilderScope<S> {
    override fun build(): Parallel = InternalParallel(name = name, children = buildChildren())
}

sealed interface ParallelAllBuilderScope<S : Any> : ControlNodeBuilderScope<S>

internal class ParallelAllBuilderScopeImpl<S : Any>(
    name: Any?,
) : ControlNodeBuilderScopeBase<S, ParallelAll, SequenceBuilderScope<S>>(name = name),
    ParallelAllBuilderScope<S> {
    override fun build(): ParallelAll = InternalParallelAll(name = name, children = buildChildren())
}
