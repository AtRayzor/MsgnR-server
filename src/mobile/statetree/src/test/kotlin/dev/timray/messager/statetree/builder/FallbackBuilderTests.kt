package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Failer
import dev.timray.messager.statetree.model.Fallback
import dev.timray.messager.statetree.model.InternalFallback
import dev.timray.messager.statetree.model.LeafState
import dev.timray.messager.statetree.model.Status
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.types.shouldBeInstanceOf

class FallbackBuilderTests :
    ShouldSpec({
        context("FallbackBuilderScope") {
            should("add children") {
                val fallback =
                    FallbackBuilderScopeImpl<String>(
                        name = null,
                    ).apply {
                        addLeafStateWithTickBehavior { Status.RUNNING }
                        addFailer {
                            addLeafStateWithTickBehavior { Status.RUNNING }
                        }
                        addFallback {
                            addSucceeder {
                                addLeafStateWithTickBehavior { Status.RUNNING }
                            }
                        }
                    }.build() as InternalFallback

                fallback.children shouldHaveSize 3
                fallback.children[0].shouldBeInstanceOf<LeafState>()
                fallback.children[1].shouldBeInstanceOf<Failer>()
                fallback.children[2].shouldBeInstanceOf<Fallback>()
            }
        }
    })
