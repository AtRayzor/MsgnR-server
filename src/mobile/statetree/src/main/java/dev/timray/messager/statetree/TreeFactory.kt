package dev.timray.messager.statetree

import dev.timray.messager.statetree.builder.StateTreeBuilderScope
import dev.timray.messager.statetree.builder.StateTreeBuilderScopeImpl
import dev.timray.messager.statetree.execution.TreeRunner
import kotlinx.coroutines.CoroutineScope

fun stateTree(
    name: String,
    coroutineScope: CoroutineScope,
    initialState: Any,
    builder: StateTreeBuilderScope<Any>.() -> Unit,
): StateTree<Any> = typedStateTree(name, coroutineScope, initialState, builder)

fun <S : Any> typedStateTree(
    name: String,
    coroutineScope: CoroutineScope,
    initialState: S,
    builder: StateTreeBuilderScope<S>.() -> Unit,
): StateTree<S> =
    StateTreeBuilderScopeImpl(
        name = name,
        executionScope = coroutineScope,
        initialState = initialState,
    ).apply { builder() }
        .let { treeBuilder ->
            val rootNode = treeBuilder.rootBuilder.build()
            val runner = TreeRunner(root = rootNode, initial = initialState, scope = coroutineScope)
            DefaultStateTree(parentScope = coroutineScope, runner = runner)
        }
