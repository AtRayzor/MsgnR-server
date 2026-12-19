package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.BinaryStatus
import dev.timray.messager.statetree.model.Condition
import dev.timray.messager.statetree.model.ConditionImpl
import dev.timray.messager.statetree.model.TreeContext

internal class ConditionBuilder<S : Any>(
    name: Any?,
    private val onTick: TreeContext<S>.() -> BinaryStatus,
) : BuilderScopeBase<Condition, ConditionBuilder<S>>(name),
    BuilderScope {
    override fun build(): Condition =
        ConditionImpl(name = name, onTick = {
            @Suppress("UNCHECKED_CAST")
            this as TreeContext<S>
            onTick()
        })
}
