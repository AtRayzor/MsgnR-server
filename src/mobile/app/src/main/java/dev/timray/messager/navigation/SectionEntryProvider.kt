package dev.timray.messager.navigation

import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.screens.accounts.onboarding.Content
import dev.timray.messager.screens.accounts.suspended.Content
import dev.timray.messager.screens.accounts.verification.Content
import dev.timray.messager.screens.sections.Content

fun EntryProviderScope<Screen>.sectionEntryProviderBuilder() {
    entry<Screen.Welcome> { screen ->
        screen.Content()
    }

    entry<Screen.Auth> { screen ->
        screen.Content()
    }

    entry<Screen.App> { screen ->
        screen.Content()
    }

    entry<Screen.Account.AccountVerification> { screen ->
        screen.Content()
    }

    entry<Screen.Account.AccountSuspended> { screen ->
        screen.Content()
    }

    entry<Screen.Account.Onboarding> {screen ->
        screen.Content()
    }
}