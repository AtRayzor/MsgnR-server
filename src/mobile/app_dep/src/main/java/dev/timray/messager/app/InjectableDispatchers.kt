package dev.timray.messager.app

import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
data class InjectableDispatchers(
    val main: CoroutineContext,
    val default: CoroutineContext,
    val io: CoroutineContext,
    val unconfined: CoroutineContext,
) {
    @Inject
    constructor() : this(
        main = Dispatchers.Main,
        default = Dispatchers.Default,
        io = Dispatchers.IO,
        unconfined = Dispatchers.Unconfined
    )
}