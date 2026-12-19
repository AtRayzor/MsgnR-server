package dev.timray.messager.screens.contacts

import dev.timray.messager.navigation.AddressBookGroupKey
import dev.timray.messager.navigation.AddressBookScreensKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.Navigator
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@AssistedInject
class AddressBookGroupNavigator(
    @Assisted initialKey: DestinationNavKey<AddressBookGroupKey>?,
) : Navigator<AddressBookGroupKey>(destinationKey = initialKey ?: AddressBookScreensKey.Contacts) {
    @AssistedFactory
    interface Factory {
        fun create(initialKey: DestinationNavKey<AddressBookGroupKey>?): AddressBookGroupNavigator
    }
}
