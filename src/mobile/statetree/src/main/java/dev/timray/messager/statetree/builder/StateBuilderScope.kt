package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.CompletionStatus
import dev.timray.messager.statetree.model.DoBehaviorScope
import dev.timray.messager.statetree.model.EntryBehaviorScope
import dev.timray.messager.statetree.model.ExitBehaviorScope
import dev.timray.messager.statetree.model.State
import dev.timray.messager.statetree.model.Status
import dev.timray.messager.statetree.model.TreeContext
import kotlinx.coroutines.awaitCancellation
import kotlin.experimental.ExperimentalTypeInference

sealed interface CoreStateBuilderScope<S : Any> : BuilderScope

sealed interface StateBuilderScope<S : Any> : CoreStateBuilderScope<S> {
    fun onTick(handler: TreeContext<S>.() -> Status)

    fun onEntry(block: EntryBehaviorScope<S>.() -> Unit)

    fun completeImmediately()

    fun runUntilCanceled()
}

internal data class BuilderPair<B : BuilderScope>(
    val block: B.() -> Unit,
    val impl: B,
)

/*internal class DecoratedStateBuilderScope<S : Any, D : Any>(
    private val innerScope: UpdaterOrCompositeStateBuilderScope<D>,
    vararg decoratorScopes: DecoratorBuilderScopeBase<Any, DecoratorNode>,
    name: Any?,
) : BuilderScopeBase<DecoratorNode, DecoratedStateBuilderScope<S, D>>(
        name,
    ),
    UpdaterOrCompositeStateBuilderScope<S> {
    private val decoratorBuilderScopes = decoratorScopes.toList()

    @Suppress("UNCHECKED_CAST")
    override fun build(): DecoratorNode =
        decoratorBuilderScopes
            .fold(innerScope as BuilderScopeBase<Node, BuilderScope>) { inner, decorator ->
                decorator.child = inner
                decorator as BuilderScopeBase<Node, BuilderScope>
            }.build() as DecoratorNode
}*/

fun <S : Any> StateBuilderScope<S>.runUntilParentExits() = onTick { Status.RUNNING }

fun <S : Any> StateBuilderScope<S>.runUntilFailure() = doActivity { awaitCancellation() }

fun <S : Any> StateBuilderScope<S>.onExit(block: ExitBehaviorScope<S>.() -> CompletionStatus) =
    (this as StateBuilderScopeBase<S, State, StateBuilderScope<S>>).run {
        onExitBehavior { block() }
    }

@JvmName("onExitDefaultReturn")
@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
fun <S : Any> StateBuilderScope<S>.onExit(block: ExitBehaviorScope<S>.() -> Unit) =
    (this as StateBuilderScopeBase<S, State, StateBuilderScope<S>>).run {
        onExitBehavior {
            block()
            CompletionStatus.DEFAULT
        }
    }

fun <S : Any> StateBuilderScope<S>.doActivity(block: suspend DoBehaviorScope<S>.() -> CompletionStatus) =
    (this as StateBuilderScopeBase<S, State, StateBuilderScope<S>>)
        .run { doActivityBehavior { block() } }

@JvmName("doActivityWithDefaultReturn")
@OptIn(ExperimentalTypeInference::class)
@OverloadResolutionByLambdaReturnType
fun <S : Any> StateBuilderScope<S>.doActivity(block: suspend DoBehaviorScope<S>.() -> Unit) =
    doActivity {
        block()
        CompletionStatus.DEFAULT
    }

internal enum class DefaultDoBehaviorKind {
    RUN_UNTIL_CANCELED,
    COMPLETE_IMMEDIATELY,
}

internal sealed class StateBuilderScopeBase<S, N, B>(
    name: Any?,
) : BuilderScopeBase<N, StateBuilderScope<S>>(name),
    StateBuilderScope<S>
    where S : Any, N : State, B : StateBuilderScope<S> {
    protected var tickBehavior: (TreeContext<S>.() -> Status)? = null
        private set
    protected var entryBehavior: (EntryBehaviorScope<S>.() -> Unit)? = null
        private set
    protected var exitBehavior: (ExitBehaviorScope<S>.() -> CompletionStatus)? = null
        private set

    protected var defaultDoBehaviorKind: DefaultDoBehaviorKind = DefaultDoBehaviorKind.RUN_UNTIL_CANCELED

    protected var exitBehaviorWithDefaultReturn: (ExitBehaviorScope<S>.() -> Unit)? = null
        private set

    protected var doBehavior: (suspend DoBehaviorScope<S>.() -> CompletionStatus)? = null

    protected var doBehaviorWithDefaultReturn: (suspend DoBehaviorScope<S>.() -> Unit)? = null

    fun doActivityBehavior(block: suspend DoBehaviorScope<S>.() -> CompletionStatus) {
        doBehaviorWithDefaultReturn = null
        doBehavior = block
    }

    override fun onTick(handler: TreeContext<S>.() -> Status) {
        tickBehavior = handler
    }

    override fun onEntry(block: EntryBehaviorScope<S>.() -> Unit) {
        entryBehavior = block
    }

    fun onExitBehavior(block: ExitBehaviorScope<S>.() -> CompletionStatus) {
        exitBehaviorWithDefaultReturn = null
        exitBehavior = block
    }

    override fun completeImmediately() {
        defaultDoBehaviorKind = DefaultDoBehaviorKind.COMPLETE_IMMEDIATELY
    }

    override fun runUntilCanceled() {
        defaultDoBehaviorKind = DefaultDoBehaviorKind.RUN_UNTIL_CANCELED
    }

    protected fun resolveDoBehavior(): suspend DoBehaviorScope<S>.() -> CompletionStatus =
        doBehavior
            .let { behavior ->
                if (behavior != null) {
                    behavior
                } else {
                    doBehaviorWithDefaultReturn?.let { defaultReturning ->
                        {
                            defaultReturning()
                            CompletionStatus.DEFAULT
                        }
                    }
                }
            }.let { behavior ->
                if (behavior != null) {
                    return@let behavior
                }

                when (defaultDoBehaviorKind) {
                    DefaultDoBehaviorKind.RUN_UNTIL_CANCELED -> {
                        ({ awaitCancellation() })
                    }

                    DefaultDoBehaviorKind.COMPLETE_IMMEDIATELY -> {
                        ({ CompletionStatus.DEFAULT })
                    }
                }
            }
}
