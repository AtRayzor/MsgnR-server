package dev.timray.messager.screens.contacts

import androidx.navigation3.runtime.metadata
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AddressBookNavDestinationKey
import dev.timray.messager.navigation.keys.AppContentKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.AppSecondaryContentKey
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey

fun NavDestinationProviderScope.contactsScreens() {
    destination<AppNavEntryGroup.AddressBookNavEntryGroup, AddressBookNavDestinationKey.ContactsSearch>(
        additionalMetadata = metadata {
            put(ContentTypeMetadataKey, AppSecondaryContentKey)
        }
    ) {
        content()
    }

    destination<AppNavEntryGroup.AddressBookNavEntryGroup, AddressBookNavDestinationKey.ContactsViewDestination>(
        additionalMetadata = metadata {
            put(ContentTypeMetadataKey, AppContentKey)
        }
    ) {
        content()
    }
}