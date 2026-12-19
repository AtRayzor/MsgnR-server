package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Node

sealed interface ChildBuilderScope<out S : Any> : BuilderScope

internal sealed class ChildBuilderScopeBase<S : Any> :
    BuilderScopeBase<Node, ChildBuilderScopeBase<S>>(null),
    ChildBuilderScope<S>
