package dev.timray.messager.utils

import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

suspend fun <T> List<Deferred<T>>.awaitAny(): T = toFlow().first()

fun <T> Deferred<T>.toFlow() =
    channelFlow {
        launch { send(await()) }
    }

fun <T> List<Deferred<T>>.toFlow() = map { deferred -> deferred.toFlow() }.merge()
