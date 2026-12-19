package dev.timray.messager.statetree.model

import kotlin.reflect.KClass

interface SubStateFilter<S : Any> : DecoratorNode

internal class SubStateFilterImpl<S : Any>(
    name: Any?,
    override val child: Node,
    substateKlass: KClass<S>,
    predicate: ((S) -> Boolean)?,
) : FilterBase(name, child, leadingFilter = { context ->
        @Suppress("UNCHECKED_CAST")
        context.state::class == substateKlass && (
            predicate == null || predicate(context.state as S)
        )
    }),
    SubStateFilter<S>
