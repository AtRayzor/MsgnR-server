package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.DecoratorNode
import dev.timray.messager.statetree.model.Node

sealed interface DecoratorBuilderScope<S : Any> :
    BuilderScope,
    DecoratorChildBuilderScope<S>,
    ControlNodeChildBuilderScope<S>,
    StateChildBuilderScope<S>

internal sealed class DecoratorBuilderScopeBase<S, N>(
    name: Any?,
) : BuilderScopeBase<N, DecoratorBuilderScope<S>>(name),
    DecoratorBuilderScope<S>
    where S : Any, N : DecoratorNode {
    internal var child: BuilderScopeBase<Node, BuilderScope>? = null
}

internal fun <S : Any, N : DecoratorNode> DecoratorBuilderScope<S>.asBase() = this as DecoratorBuilderScopeBase<S, N>
