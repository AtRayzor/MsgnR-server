package dev.timray.messager.statetree.builder

import dev.timray.messager.statetree.model.Status
import io.kotest.core.spec.style.ShouldSpec

class DecoratorBuilderTests :
    ShouldSpec({
        context("FailerBuilderScope") {
            should("correctly build failer") {
                FailerBuilderScopeImpl<String>("Failer")
                    .apply { addLeafStateWithTickBehavior { Status.RUNNING } }
                    .build()
            }
        }
    })
