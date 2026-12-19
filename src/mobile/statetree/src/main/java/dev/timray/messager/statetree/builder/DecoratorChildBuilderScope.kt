package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Event
import kotlin.reflect.KClass
import kotlin.reflect.full.isSubclassOf

sealed interface DecoratorChildBuilderScopeBase

sealed interface DecoratorChildBuilderScope<S : Any> :
    ChildBuilderScope<S>,
    DecoratorChildBuilderScopeBase {
    fun addRepeater(block: RepeaterBuilderScope<S>.() -> Unit)

    fun addRepeater(
        name: Any?,
        block: RepeaterBuilderScope<S>.() -> Unit,
    )

    fun addInverter(
        name: Any?,
        block: InverterBuilderScope<S>.() -> Unit,
    )

    fun addInverter(block: InverterBuilderScope<S>.() -> Unit)

    fun addSucceeder(
        name: Any?,
        block: SucceederBuilderScope<S>.() -> Unit,
    )

    fun addSucceeder(block: SucceederBuilderScope<S>.() -> Unit)

    fun addFailer(
        name: Any?,
        block: FailerBuilderScope<S>.() -> Unit,
    )

    fun addFailer(block: FailerBuilderScope<S>.() -> Unit)

    fun <Sub : S> addSubStateFilter(
        name: Any?,
        klass: KClass<Sub>,
        predicate: ((Sub) -> Boolean)? = null,
        block: SubStateFilterBuilderScope<Sub>.() -> Unit,
    )

    fun <Sub : S> addSubStateFilter(
        klass: KClass<Sub>,
        predicate: ((Sub) -> Boolean)? = null,
        block: SubStateFilterBuilderScope<Sub>.() -> Unit,
    )

    fun addStateFilter(
        name: Any,
        predicate: (S) -> Boolean,
        block: StateFilterBuilderScope<S>.() -> Unit,
    )

    fun addStateFilter(
        predicate: (S) -> Boolean,
        block: StateFilterBuilderScope<S>.() -> Unit,
    )

    fun addEventFilter(
        name: Any,
        predicate: (Event?) -> Boolean,
        block: EventFilterBuilderScope<S>.() -> Unit,
    )

    fun addEventFilter(
        predicate: (Event?) -> Boolean,
        block: EventFilterBuilderScope<S>.() -> Unit,
    )

    fun <D : Any> addDeriver(
        name: Any,
        derive: (S) -> D,
        update: (S, D) -> S,
        block: DeriverBuilderScope<D>.() -> Unit,
    )

    fun <D : Any> addDeriver(
        derive: (S) -> D,
        update: (S, D) -> S,
        block: DeriverBuilderScope<D>.() -> Unit,
    )
}

inline fun <reified E : Event> DecoratorChildBuilderScopeBase.addEventFilter(noinline block: EventFilterBuilderScope<*>.() -> Unit) =
    (this as DecoratorBuilderScope<*>).addEventFilter(predicate = { event ->
        event != null && event::class.isSubclassOf(E::class)
    }, block = block)

inline fun <reified S : Any, reified Sub : S> DecoratorChildBuilderScope<S>.addSubStateFilter(
    name: Any?,
    noinline block: SubStateFilterBuilderScope<Sub>.() -> Unit,
) = addSubStateFilter(name = name, klass = Sub::class, block = block)

inline fun <reified S : Any, reified Sub : S> DecoratorChildBuilderScope<S>.addSubStateFilter(
    noinline block: SubStateFilterBuilderScope<Sub>.() -> Unit,
) = addSubStateFilter(klass = Sub::class, block = block)

internal class DecoratorChildBuilderScopeImpl<S : Any>(
    val setDecorator: (DecoratorBuilderScope<S>) -> Unit,
) : DecoratorChildBuilderScope<S> {
    override fun addRepeater(block: RepeaterBuilderScope<S>.() -> Unit) = addRepeaterCore(block)

    override fun addRepeater(
        name: Any?,
        block: RepeaterBuilderScope<S>.() -> Unit,
    ) = addRepeaterCore(block, name)

    override fun addInverter(
        name: Any?,
        block: InverterBuilderScope<S>.() -> Unit,
    ) = addInverterCore(block, name)

    override fun addInverter(block: InverterBuilderScope<S>.() -> Unit) = addInverterCore(block)

    override fun addSucceeder(
        name: Any?,
        block: SucceederBuilderScope<S>.() -> Unit,
    ) = addSucceederCore(block, name)

    override fun addSucceeder(block: SucceederBuilderScope<S>.() -> Unit) = addSucceederCore(block)

    override fun addFailer(
        name: Any?,
        block: FailerBuilderScope<S>.() -> Unit,
    ) = addFailerCore(block, name)

    override fun addFailer(block: FailerBuilderScope<S>.() -> Unit) = addFailerCore(block)

    override fun <Sub : S> addSubStateFilter(
        name: Any?,
        klass: KClass<Sub>,
        predicate: ((Sub) -> Boolean)?,
        block: SubStateFilterBuilderScope<Sub>.() -> Unit,
    ) = addSubStateFilterCore(
        block = block,
        name = name,
        predicate = predicate,
        klass = klass,
    )

    override fun <Sub : S> addSubStateFilter(
        klass: KClass<Sub>,
        predicate: ((Sub) -> Boolean)?,
        block: SubStateFilterBuilderScope<Sub>.() -> Unit,
    ) = addSubStateFilterCore(
        block = block,
        name = null,
        predicate = predicate,
        klass = klass,
    )

    override fun addStateFilter(
        name: Any,
        predicate: (S) -> Boolean,
        block: StateFilterBuilderScope<S>.() -> Unit,
    ) = addStateFilterCore(
        name = name,
        predicate = predicate,
        block = block,
    )

    override fun addStateFilter(
        predicate: (S) -> Boolean,
        block: StateFilterBuilderScope<S>.() -> Unit,
    ) = addStateFilterCore(
        name = null,
        predicate = predicate,
        block = block,
    )

    override fun addEventFilter(
        name: Any,
        predicate: (Event?) -> Boolean,
        block: EventFilterBuilderScope<S>.() -> Unit,
    ) = addEventFilterCore(
        name = name,
        predicate = predicate,
        block = block,
    )

    override fun addEventFilter(
        predicate: (Event?) -> Boolean,
        block: EventFilterBuilderScope<S>.() -> Unit,
    ) = addEventFilterCore(
        name = null,
        predicate = predicate,
        block = block,
    )

    override fun <D : Any> addDeriver(
        name: Any,
        derive: (S) -> D,
        update: (S, D) -> S,
        block: DeriverBuilderScope<D>.() -> Unit,
    ) = addDeriverCore(
        name = name,
        derive = derive,
        update = update,
        block = block,
    )

    override fun <D : Any> addDeriver(
        derive: (S) -> D,
        update: (S, D) -> S,
        block: DeriverBuilderScope<D>.() -> Unit,
    ) = addDeriverCore(name = null, derive = derive, update = update, block = block)

    private fun <D : Any> addDeriverCore(
        name: Any?,
        derive: (S) -> D,
        update: (S, D) -> S,
        block: DeriverBuilderScope<D>.() -> Unit,
    ) {
        DeriverBuilderScopeImpl(
            name = name,
            deriver = derive,
            updater = update,
        ).apply {
            block()
        }.also { builder -> setDecorator(DeriverBuilderScopeBridge(name = name, impl = builder)) }
    }

    private fun addFailerCore(
        block: FailerBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        FailerBuilderScopeImpl<S>(name)
            .apply { block() }
            .also { builder -> setDecorator(builder) }
    }

    private fun addSucceederCore(
        block: SucceederBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        SucceederBuilderScopeImpl<S>(name)
            .apply { block() }
            .also { builder -> setDecorator(builder) }
    }

    private fun addRepeaterCore(
        block: RepeaterBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        RepeaterBuilderScopeImpl<S>(name)
            .apply { block() }
            .also { builder -> setDecorator(builder) }
    }

    private fun addInverterCore(
        block: InverterBuilderScope<S>.() -> Unit,
        name: Any? = null,
    ) {
        InverterBuilderScopeImpl<S>(name)
            .apply { block() }
            .also { builder -> setDecorator(builder) }
    }

    private val addSubStateFilterLock = Any()

    private fun <Sub : S> addSubStateFilterCore(
        block: SubStateFilterBuilderScope<Sub>.() -> Unit,
        name: Any? = null,
        klass: KClass<Sub>,
        predicate: ((Sub) -> Boolean)?,
    ) = synchronized(addSubStateFilterLock) {
        @Suppress("UNCHECKED_CAST")
        SubStateBuilderScopeImpl(name, klass, predicate)
            .apply { block() }
            .also { builder -> setDecorator(builder as DecoratorBuilderScope<S>) }
        Unit
    }

    private fun addStateFilterCore(
        block: StateFilterBuilderScope<S>.() -> Unit,
        name: Any? = null,
        predicate: ((S) -> Boolean),
    ) {
        @Suppress("UNCHECKED_CAST")
        StateFilterBuilderScopeImpl(name, predicate)
            .apply { block() }
            .also { builder -> setDecorator(builder as DecoratorBuilderScope<S>) }
    }

    private fun addEventFilterCore(
        block: EventFilterBuilderScope<S>.() -> Unit,
        name: Any? = null,
        predicate: ((Event?) -> Boolean),
    ) {
        @Suppress("UNCHECKED_CAST")
        EventFilterBuilderScopeImpl<S>(name, predicate)
            .apply { block() }
            .also { builder -> setDecorator(builder as DecoratorBuilderScope<S>) }
    }
}
