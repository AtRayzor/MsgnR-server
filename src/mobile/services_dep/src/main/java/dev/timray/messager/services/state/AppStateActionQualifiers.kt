package dev.timray.messager.services.state

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OnEntry

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OnExit
