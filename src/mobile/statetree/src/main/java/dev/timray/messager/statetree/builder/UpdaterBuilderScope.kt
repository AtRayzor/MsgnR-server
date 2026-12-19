package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.ControlNode
import dev.timray.messager.statetree.model.Event
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.Updater
import dev.timray.messager.statetree.model.UpdaterCollectionScope
import dev.timray.messager.statetree.model.UpdaterImpl

sealed interface UpdaterBuilderScope<E : Event, S : Any> :
    UpdaterOrCompositeStateBuilderScope<S>,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal class UpdaterBuilderScopeImpl<E : Event, S : Any>(
    name: Any?,
    private val updater: UpdaterCollectionScope<E, S>.() -> Unit,
    internal val container: SetChildContainer<Node> = SetChildContainer(),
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
) : BuilderScopeBase<Updater<S>, UpdaterBuilderScope<E, S>>(
        name,
    ),
    UpdaterOrCompositeStateBuilderScope<S>,
    UpdaterBuilderScope<E, S>,
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateChildBuilder {
    private var childBuilder: BuilderScopeBase<Node, BuilderScope>? = null

    init {
        container.setChild = { scope ->
            childBuilder = scope
        }
    }

    override fun build(): Updater<S> =
        childBuilder?.build()?.let { child ->
            UpdaterImpl(name = name, child = child, handler = updater)
        } ?: error("No child was added, but one child is required.")
}
