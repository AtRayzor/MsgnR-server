package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.DefaultLeafState
import dev.timray.messager.statetree.model.LeafState

sealed interface LeafStateBuilderScope<S : Any> : StateBuilderScope<S>

internal class LeafStateBuilderScopeImpl<S : Any>(
    name: Any?,
) : StateBuilderScopeBase<S, LeafState, LeafStateBuilderScope<S>>(name),
    LeafStateBuilderScope<S> {
    override fun build(): LeafState =
        DefaultLeafState(
            name = name,
            onTickBehavior = tickBehavior ?: error("The tick behavior was never declared."),
            entryBehavior = entryBehavior,
            exitBehavior = exitBehavior,
            doBehavior = resolveDoBehavior(),
        )
}
