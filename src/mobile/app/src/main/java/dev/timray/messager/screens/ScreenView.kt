package dev.timray.messager.screens

import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.GroupKey

interface ScreenView<K : GroupKey> {
    val entryProvider: EntryProviderScope<DestinationNavKey<K>>.() -> Unit
}
