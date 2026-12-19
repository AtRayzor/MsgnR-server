package dev.timray.messager.utils

import androidx.navigation3.runtime.NavEntry
import dev.timray.messager.navigation.keys.GroupMetadataKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey

fun <T : Any> List<NavEntry<T>>.takeLastGroup(): List<NavEntry<T>> {
    val lastMetadata = last().metadata[GroupMetadataKey.key] as? NavEntryGroupKey
        ?: return listOf()
    return indices
        .toList()
        .takeLastWhile { idx -> this[idx].metadata[GroupMetadataKey.key] == lastMetadata }
        .map { this[it] }
}