package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.CompositeState
import dev.timray.messager.statetree.model.ControlNode
import dev.timray.messager.statetree.model.DefaultCompositeState
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.State

sealed interface CompositeStateBuilderScope<S : Any> :
    StateBuilderScope<S>,
    UpdaterOrCompositeStateBuilderScope<S>

internal class CompositeStateBuilderScopeImpl<S : Any>(
    name: Any?,
    private val container: SetChildContainer<Node> = SetChildContainer(),
    private val decoratorChildBuilder: DecoratorChildBuilderScopeImpl<S> =
        DecoratorChildBuilderScopeImpl { scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        },
    private val controlNodeChildBuilder: ControlNodeChildBuilderScopeImpl<S, ControlNode, ControlNodeChildBuilderScope<S>> =
        ControlNodeChildBuilderScopeImpl { scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        },
    private val stateChildBuilder: StateChildBuilderScopeImpl<S, State, RepeaterBuilderScopeImpl<S>> =
        StateChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
) : StateBuilderScopeBase<S, CompositeState, CompositeStateBuilderScope<S>>(name),
    CompositeStateBuilderScope<S>,
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateChildBuilder {
    private var childBuilder: BuilderScopeBase<Node, BuilderScope>? = null

    init {
        container.setChild = { scope ->
            childBuilder = scope
        }
    }

    override fun build(): CompositeState =
        DefaultCompositeState(
            name = name,
            child = childBuilder?.build() ?: error(noChildFoundErrorFactory(name)),
            onTickBehavior =
                tickBehavior ?: error("No tick behavior was specified. Please ensure 'onTick' is configured for all state nodes."),
            entryBehavior = entryBehavior,
            exitBehavior = exitBehavior,
            doBehavior = resolveDoBehavior(),
        )
}

private fun noChildFoundErrorFactory(name: Any?) =

    "Composite states require a child to be defined." +
        if (name != null) {
            "  Please a child node to \"$name\" ."
        } else {
            ""
        }
