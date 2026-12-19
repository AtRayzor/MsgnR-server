package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.BinaryStatus
import dev.timray.messager.statetree.model.ControlNode
import dev.timray.messager.statetree.model.InternalRootNode
import dev.timray.messager.statetree.model.Node
import dev.timray.messager.statetree.model.RootNode
import dev.timray.messager.statetree.model.RootState
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.Succeeder
import dev.timray.messager.statetree.model.TerminateTreeEvent

sealed interface StateTreeRootBuilderScope<S : Any> :
    BuilderScope,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal class StateTreeRootBuilderScopeImpl<S : Any>(
    name: Any?,
    val container: SetChildContainer<Node> = SetChildContainer(),
    private val decoratorChildBuilder: DecoratorChildBuilderScopeImpl<S> =
        DecoratorChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val controlNodeChildBuilder:
        ControlNodeChildBuilderScopeImpl<S, ControlNode, ControlNodeChildBuilderScope<S>> =
        ControlNodeChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
    private val stateNodeChildBuilder:
        StateChildBuilderScopeImpl<S, State, StateChildBuilderScope<S>> =
        StateChildBuilderScopeImpl({ scope ->
            container.setChild(scope as BuilderScopeBase<Node, BuilderScope>)
        }),
) : BuilderScopeBase<RootNode, StateTreeRootBuilderScope<S>>(name),
    StateTreeRootBuilderScope<S>,
    DecoratorChildBuilderScope<S> by decoratorChildBuilder,
    ControlNodeChildBuilderScope<S> by controlNodeChildBuilder,
    StateChildBuilderScope<S> by stateNodeChildBuilder {
    internal var rootChildBuilder: BuilderScopeBase<Node, BuilderScope>? = null
        private set

    init {
        container.setChild = { builder ->
            rootChildBuilder = builder
        }
    }

    override fun build(): RootNode =
        rootChildBuilder
            ?.build()
            ?.let { rootChild ->
                Succeeder(
                    name = "${name}__SUCCEEDER",
                    child =
                        RootState<S>(
                            name = "${name}__ROOT",
                            rootChild,
                            BinaryStatus.FAILURE,
                        ),
                    allowFail = {
                        event ==
                            TerminateTreeEvent
                    },
                )
            }?.let { rootState ->
                InternalRootNode(name = "${name}__ROOT_STATE", rootState)
            } ?: error("The root requires a child node.")
}
