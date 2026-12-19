package dev.timray.messager.services.data.connections

import android.util.Log
import dev.timray.srk.HubConnection
import dev.timray.srk.on
import dev.timray.srk.onWithResult
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

class HubConnectionProvider(
    val hubConnection: HubConnection,
) {
    val hubConnectionDispatcher = Executors.newFixedThreadPool(3).asCoroutineDispatcher()

    suspend fun connect() =
        coroutineScope {
            startConnection()
        }

    private suspend fun startConnection() =
        withContext(hubConnectionDispatcher) {
            try {
                hubConnection.start()
            } catch (exc: Throwable) {
                Log.e(
                    "SignalR",
                    "An exception occurred while trying to connect to SignalR.",
                    exc,
                )
            }
        }

    inline fun <reified T : Any> createFlow(target: String): Flow<T> =
        hubConnection
            .on(target, param1 = T::class)

    inline fun <reified T : Any, reified R : Any> createFlow(
        target: String,
        noinline resultCallback: suspend (T) -> R,
    ): Flow<T> {
        Log.d("Hub", "Create flow for method '$target'.")
        return try {
            hubConnection
                .onWithResult(methodName = target, param1 = T::class, resultKlass = R::class, resultHandler = resultCallback)
                .onEach { message ->
                    Log.d("Hub", "A notification message of type '${message::class}' was returned.")
                }.flowOn(hubConnectionDispatcher)
        } catch (tr: Throwable) {
            Log.d("Hub", "An unexpected error occurred while attempting to register a message handler.", tr)
            emptyFlow()
        }
    }
}
