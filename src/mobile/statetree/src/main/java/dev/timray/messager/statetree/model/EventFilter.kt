package dev.timray.messager.statetree.model

internal interface EventFilter : DecoratorNode

internal class EventFilterImpl(
    name: Any?,
    child: Node,
    predicate: (Event?) -> Boolean,
) : FilterBase(name, child, leadingFilter = { context ->
        predicate(context.event)
    }),
    EventFilter
