package dev.timray.messager.statetree.builder

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.nulls.shouldNotBeNull

class DeriverBuilderTest :
    ShouldSpec({
        context("DeriverBuilderScopeBridge") {
            val deriver =
                DeriverBuilderScopeBridge(
                    name = null,
                    impl =
                        DeriverBuilderScopeImpl(name = null, deriver = { "" }, updater = {
                            s,
                            d,
                            ->
                            ""
                        }),
                ).apply { addLeafState() }
                    .build()
            deriver.shouldNotBeNull()
        }
    })
