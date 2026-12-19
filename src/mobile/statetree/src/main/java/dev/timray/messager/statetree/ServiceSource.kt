package dev.timray.messager.statetree

import kotlin.reflect.KClass

interface ServiceSource {
    fun <T : Any> getService(klass: KClass<T>): T?

    fun <T : Any> getKeyedService(
        klas: KClass<T>,
        key: Any,
    ): T?
}
