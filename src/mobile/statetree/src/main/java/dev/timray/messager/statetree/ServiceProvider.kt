package dev.timray.messager.statetree

import kotlin.reflect.KClass

interface ServiceProvider {
    fun <T : Any> getService(klass: KClass<T>): T?

    fun <T : Any> getServiceSet(klass: KClass<T>): Set<T>?

    fun <T : Any> getKeyedService(
        klass: KClass<T>,
        key: Any,
    ): T?
}

public inline fun <reified T : Any> ServiceProvider.getService() = getService(T::class)

public inline fun <reified T : Any> ServiceProvider.getServiceSet() = getServiceSet(T::class)

public inline fun <reified T : Any> ServiceProvider.getKeyedService(key: Any) = getKeyedService(T::class, key)

public inline fun <reified T : Any> ServiceProvider.getRequiredService() =
    getService(T::class)
        ?: error("No service of type '${T::class.qualifiedName}' is available from the registered sources.")

public inline fun <reified T : Any> ServiceProvider.getRequiredKeyedService(key: Any) =
    getService(T::class)
        ?: error("No service of type '${T::class.qualifiedName}' with key $key is available from the registered sources.")
