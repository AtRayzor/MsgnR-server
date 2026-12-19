package dev.timray.messager.services.data.remote.repositories

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

sealed class RepositoryResponse<out T, out E> {
    data class Success<T, E>(
        val data: T,
    ) : RepositoryResponse<T, E>()

    data class Error<T, E>(
        val error: E,
    ) : RepositoryResponse<T, E>()

    companion object {
        fun <T, E> create(
            exceptionHandler: (Exception) -> E,
            callback: () -> T,
        ): RepositoryResponse<T, E> =
            try {
                RepositoryResponse.Success(callback())
            } catch (exc: Exception) {
                RepositoryResponse.Error(exceptionHandler(exc))
            }
    }
}

class RepositoryFlowMappingScope<T, U> {
    private val sharedFlow = MutableSharedFlow<U>()

    suspend fun Flow<T>.mapToSharedFlow(mapper: (T) -> U): SharedFlow<U> {
        collect {
            sharedFlow.emit(mapper(it))
        }

        return sharedFlow
    }
}

interface RepositoryQueryFlows<out T, out E> {
    val dataFlow: SharedFlow<T>
    val errorFlow: SharedFlow<E>

    suspend fun collect(
        onError: suspend (E) -> Unit = {},
        onData: suspend (T) -> Unit,
    )

    companion object {
        fun <T, E> create(dataFlow: SharedFlow<T>): RepositoryQueryFlows<T, E> =
            create(dataFlow = dataFlow, errorFlow = MutableSharedFlow())

        fun <T, E> create(
            dataFlow: SharedFlow<T>,
            errorFlow: SharedFlow<E>,
        ): RepositoryQueryFlows<T, E> =
            RepositoryQueryFlowsImpl(
                dataFlow = dataFlow,
                errorFlow = errorFlow,
            )

        fun <T, E> create(): RepositoryQueryFlows<T, E> =
            RepositoryQueryFlowsImpl(
                dataFlow = MutableSharedFlow<T>(),
                errorFlow = MutableSharedFlow<E>(),
            )

        suspend fun <T, E> create(
            callback: suspend () -> T,
            exceptionHandler: (Exception) -> E,
            delayMillis: Long = 120_000,
        ): RepositoryQueryFlows<T, E> {
            val dataFlow = MutableSharedFlow<T>()
            val errorFlow = MutableSharedFlow<E>()

            while (true) {
                try {
                    val data = callback()
                    dataFlow.emit(data)
                } catch (exc: Exception) {
                    errorFlow.emit(exceptionHandler(exc))
                }
                delay(delayMillis)
            }
        }

        suspend fun <T, U> fromFlow(
            mapper: suspend RepositoryFlowMappingScope<T, U>.() -> SharedFlow<U>,
        ): RepositoryQueryFlows<U, RepositoryError> =
            RepositoryFlowMappingScope<T, U>().run {
                RepositoryQueryFlowsImpl(
                    dataFlow = mapper(),
                    errorFlow = MutableSharedFlow(),
                )
            }
    }
}

class MutableRepositoryFlows<T, E> : RepositoryQueryFlows<T, E> {
    private val _dataFlow = MutableSharedFlow<T>()
    private val _errorFlow = MutableSharedFlow<E>()

    override val dataFlow: SharedFlow<T>
        get() = _dataFlow
    override val errorFlow: SharedFlow<E>
        get() = _errorFlow

    override suspend fun collect(
        onError: suspend (E) -> Unit,
        onData: suspend (T) -> Unit,
    ) {
        coroutineScope {
            launch { dataFlow.collect { onData(it) } }
            launch { errorFlow.collect { onError(it) } }
        }
    }

    suspend fun emitData(value: T) = _dataFlow.emit(value)

    suspend fun emitError(error: E) = _errorFlow.emit(error)
}

private class RepositoryQueryFlowsImpl<out T, out E>(
    override val dataFlow: SharedFlow<T>,
    override val errorFlow: SharedFlow<E>,
) : RepositoryQueryFlows<T, E> {
    override suspend fun collect(
        onError: suspend (E) -> Unit,
        onData: suspend (T) -> Unit,
    ) {
        coroutineScope {
            launch { dataFlow.collect { onData(it) } }
            launch { errorFlow.collect { onError(it) } }
        }
    }
}
