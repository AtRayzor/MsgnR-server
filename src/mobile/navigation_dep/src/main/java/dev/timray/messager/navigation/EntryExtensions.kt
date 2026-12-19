package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavEntry
import dev.timray.messager.navigation.keys.ContentTypeKey
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.GroupMetadataKey
import dev.timray.messager.navigation.keys.NavEntryGroupKey

fun <T : Any> NavEntry<T>.getGroupKeyOrNull(): NavEntryGroupKey? =
    metadata[GroupMetadataKey.toString()] as? NavEntryGroupKey

fun <T : Any> NavEntry<T>.getLayoutKeyOrNull() =
    metadata[ContentTypeMetadataKey.toString()] as? ContentTypeKey
