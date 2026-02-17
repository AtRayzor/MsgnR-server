package dev.timray.messager.navigation

import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.screens.sections.Content

fun EntryProviderScope<Section>.sectionEntryProviderBuilder() {
    entry<Section.Welcome> { section ->
        section.Content()
    }

    entry<Section.Auth> { section ->
        section.Content()
    }

    entry<Section.App> { section ->
        section.Content()
    }
}