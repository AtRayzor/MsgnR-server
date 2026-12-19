package dev.timray.messager.statetree.model

interface StateFilter<S> : DecoratorNode

internal class StateFilterImpl<S>(
    name: Any?,
    override val child: Node,
    predicate: ((S) -> Boolean),
) : FilterBase(name, child, leadingFilter = { context ->
        @Suppress("UNCHECKED_CAST")
        (predicate(context.state as S))
    }),
    StateFilter<S>
