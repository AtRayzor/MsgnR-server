package dev.timray.messager.services.di

import dev.timray.messager.services.contacts.LocalContactListSource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.ExperimentalMetroApi

@OptIn(ExperimentalMetroApi::class)
@ContributesTo(AppScope::class)
interface ServicesAppScopeGraphExtensions {
    val localContactListSource: LocalContactListSource
}
