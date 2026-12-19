package dev.timray.messager.services.remote.network.notification

import dev.timray.messager.services.local.data.repositories.LocalConversationRepository
import dev.timray.messager.services.remote.data.dtos.notification.ResourceName
import dev.timray.messager.services.remote.data.dtos.notification.SingleItemNotificationDto
import dev.timray.messager.services.remote.data.repositories.RemoteAddressBookRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ResourceNotificationHandler<*>>())
internal class ContactNotificationHandler(
    private val remoteRepository: RemoteAddressBookRepository,
    private val localRepository: LocalConversationRepository,
) : ResourceNotificationHandler<SingleItemNotificationDto>(ResourceName.CONTACT) {
    override suspend fun handle(request: SingleItemNotificationDto) {
    }
}
