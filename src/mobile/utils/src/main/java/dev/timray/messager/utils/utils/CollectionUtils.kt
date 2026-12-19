package dev.timray.messager.utils.utils

fun <T, K> List<T>.dedupeBy(selector: (T) -> K): List<T> =
    groupBy(selector).values.map { group -> group.first() }

fun <T> List<T>.dedupe(): List<T> = dedupeBy { value -> value }
