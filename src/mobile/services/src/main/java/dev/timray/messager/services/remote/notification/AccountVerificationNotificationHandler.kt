package dev.timray.messager.services.remote.network.notification

/*@Inject
@SingleIn(AppCoroutineScope::class)
internal class AccountVerificationNotificationHandler(
    notificationRequestSource: NotificationSource,
    @AppCoroutineScope coroutineScope: CoroutineScope,
    private val appEventPublisher: AppEventPublisher,
    private val cache: UserInfoCache,
) : NotificationHandler<AccountVerificationNotificationDto>(
        key = "ACCOUNT_VERIFICATION_NOTIFICATION_HANDLER",
        messageType = AccountVerificationNotificationDto::class,
        notificationRequestSource,
        coroutineScope,
    ) {
    override suspend fun handle(request: AccountVerificationNotificationDto) {
        if (!request.successful) {
            return
        }

        when (request.reason) {
            AccountVerificationRequiredReason.NEVER_VERIFIED -> {
                appEventPublisher.publish(AccountEvent.NewUserEmailConfirmed)
            }

            AccountVerificationRequiredReason.MODIFIED -> {
                cache.userInfo.also { info ->
                    if (info !is UserInfo.Onboarded) {
                        return
                    }

                    appEventPublisher.publish(AccountEvent.ModifiedEmailConfirmed(info))
                }
            }
        }
    }
}*/
