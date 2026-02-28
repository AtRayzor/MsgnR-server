package dev.timray.messager.connections


import com.google.gson.Gson
import com.launchdarkly.eventsource.EventSource
import com.launchdarkly.eventsource.StreamException
import com.launchdarkly.eventsource.StreamIOException
import dev.timray.messager.data.contracts.accounts.MessageEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow


class ServerSentEventClient(private val eventSource: EventSource, private val gson: Gson) {
    private var isClosed = false

    fun start() = eventSource.start()

    fun close() {
        isClosed = true
        eventSource.close()
    }

    fun read(): MessageEvent? {
        return try {
            val event = eventSource.readMessage() ?: return null
            val message = if (event.eventName == "message") event.data else return null
            gson.fromJson(message, MessageEvent::class.java)
        } catch (_: StreamException) {
            null
        }
    }

    fun readAsFlow(): Flow<MessageEvent> {
        return flow {
            while (!isClosed) {
                try {
                    val event = read() ?: continue
                    emit(event)
                } catch (_: StreamIOException) {
                    continue
                }
            }
        }
    }
}