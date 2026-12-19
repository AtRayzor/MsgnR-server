package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.DefaultCompositeState
import dev.timray.messager.statetree.model.DefaultLeafState
import dev.timray.messager.statetree.model.Fallback
import dev.timray.messager.statetree.model.Status
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.types.shouldBeInstanceOf

class StateBuilderScopeTests :
    ShouldSpec({
        context("LeafStateBuilderScope") {
            should("should populate behavior handlers") {
                val leafState =
                    LeafStateBuilderScopeImpl<String>(
                        name = null,
                    ).apply {
                        onTick { Status.RUNNING }
                        onEntry { }
                        onExit { }
                        doActivity { }
                    }.build() as DefaultLeafState<String>

                leafState.hasEntryBehavior.shouldBeTrue()
                leafState.hasExitBehavior.shouldBeTrue()
                leafState.hasDoBehavior.shouldBeTrue()
            }

            should("throw when onTick not set") {

                shouldThrow<IllegalStateException> {
                    LeafStateBuilderScopeImpl<String>(name = null)
                        .apply { }
                        .build() as DefaultLeafState<String>
                }
            }
        }

        context("CompositeStateBuilderScope") {
            should("should populate behavior handlers and child") {
                val compositeState =
                    CompositeStateBuilderScopeImpl<String>(
                        name = null,
                    ).apply {
                        onTick { Status.RUNNING }
                        onEntry { }
                        onExit { }

                        addFallback {
                            addLeafStateWithTickBehavior { Status.RUNNING }
                        }
                    }.build() as DefaultCompositeState<String>
                compositeState.hasEntryBehavior.shouldBeTrue()
                compositeState.hasExitBehavior.shouldBeTrue()
                compositeState.child.shouldBeInstanceOf<Fallback>()
            }

            should("throw when onTick is not set") {
                shouldThrow<IllegalStateException> {

                    CompositeStateBuilderScopeImpl<String>(
                        name = null,
                    ).apply {
                        addFallback {
                            addLeafStateWithTickBehavior { Status.RUNNING }
                        }
                    }.build()
                }
            }

            should("throw when child not set is not set") {
                shouldThrow<IllegalStateException> {

                    CompositeStateBuilderScopeImpl<String>(
                        name = null,
                    ).apply {
                        onTick { Status.RUNNING }
                    }.build()
                }
            }
        }
    })
