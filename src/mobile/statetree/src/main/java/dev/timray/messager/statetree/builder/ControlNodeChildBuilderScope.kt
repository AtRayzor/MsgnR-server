package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.ControlNode

sealed interface ControlNodeChildBuilderScope<S : Any> : BuilderScope {
    fun addSequence(
        name: Any,
        builder: SequenceBuilderScope<S>.() -> Unit,
    )

    fun addSequence(builder: SequenceBuilderScope<S>.() -> Unit)

    fun addFallback(
        name: Any,
        builder: FallbackBuilderScope<S>.() -> Unit,
    )

    fun addFallback(builder: FallbackBuilderScope<S>.() -> Unit)

    fun addParallel(
        name: Any,
        builder: ParallelBuilderScope<S>.() -> Unit,
    )

    fun addParallel(builder: ParallelBuilderScope<S>.() -> Unit)

    fun addParallelAll(
        name: Any,
        builder: ParallelAllBuilderScope<S>.() -> Unit,
    )

    fun addParallelAll(builder: ParallelAllBuilderScope<S>.() -> Unit)
}

internal class ControlNodeChildBuilderScopeImpl<S, N, B>(
    val setControlNode: (ControlNodeBuilderScope<S>) -> Unit,
) : ControlNodeChildBuilderScope<S>
    where S : Any, N : ControlNode, B : ControlNodeChildBuilderScope<S> {
    override fun addSequence(
        name: Any,
        builder: SequenceBuilderScope<S>.() -> Unit,
    ) = addSequenceCore(builder, name)

    override fun addSequence(builder: SequenceBuilderScope<S>.() -> Unit) = addSequenceCore(builder = builder)

    override fun addFallback(
        name: Any,
        builder: FallbackBuilderScope<S>.() -> Unit,
    ) = addFallbackCore(builder, name)

    override fun addFallback(builder: FallbackBuilderScope<S>.() -> Unit) = addFallbackCore(builder)

    override fun addParallel(
        name: Any,
        builder: ParallelBuilderScope<S>.() -> Unit,
    ) = addParallelCore(builder, name)

    override fun addParallel(builder: ParallelBuilderScope<S>.() -> Unit) = addParallelCore(builder)

    override fun addParallelAll(
        name: Any,
        builder: ParallelAllBuilderScope<S>.() -> Unit,
    ) = addParallelAllCore(builder, name)

    override fun addParallelAll(builder: ParallelAllBuilderScope<S>.() -> Unit) = addParallelAllCore(builder)

    private fun addSequenceCore(
        builder: SequenceBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        SequenceBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { builder -> setControlNode(builder) }
    }

    private fun addFallbackCore(
        builder: FallbackBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        FallbackBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { builder -> setControlNode(builder) }
    }

    private fun addParallelCore(
        builder: ParallelBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        ParallelBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { builder -> setControlNode(builder) }
    }

    private fun addParallelAllCore(
        builder: ParallelAllBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        ParallelAllBuilderScopeImpl<S>(name)
            .apply { builder() }
            .also { builder -> setControlNode(builder) }
    }
}
