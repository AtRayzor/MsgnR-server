package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.StateTreeDsl
import dev.timray.messager.statetree.model.Node

@StateTreeDsl
sealed interface BuilderScope

internal sealed class BuilderScopeBase<N : Node, B : BuilderScope>(
    protected val name: Any?,
) {
    abstract fun build(): N
}
