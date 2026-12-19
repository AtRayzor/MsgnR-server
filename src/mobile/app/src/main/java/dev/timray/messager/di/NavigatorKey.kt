package dev.timray.messager.di

import dev.zacsweers.metro.MapKey
import kotlin.reflect.KClass

@MapKey
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class NavigatorKey(
    val key: KClass<*>,
)
