package dev.timray.messager.services.remote.network.notification

import dev.timray.messager.services.account.AccountDataLoader
import dev.timray.messager.services.remote.data.dtos.notification.AccountNotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.DtoNotificationAccountStatus
import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<NotificationRequestHandler>())
class AccountNotificationHandler(
    private val accountDataLoader: AccountDataLoader,
) : NotificationHandler<AccountNotificationDto> {
    override fun canHandleRequest(request: NotificationDto): Boolean = request is AccountNotificationDto

    override suspend fun handleRequest(request: NotificationDto) =
        (request as AccountNotificationDto).let { request ->

            when (request.status) {
                DtoNotificationAccountStatus.NEW -> {
                    accountDataLoader.loadNew()
                }

                DtoNotificationAccountStatus.UPDATED -> {
                    accountDataLoader.loadUpdated()
                }
            }
        }
}
