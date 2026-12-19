package dev.timray.messager.data.remote.mappings

import dev.timray.messager.services.data.remote.contracts.notifications.AccountNotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.MultipleItemNotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationAccountStatus
import dev.timray.messager.services.data.remote.contracts.notifications.NotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.ResourceAction
import dev.timray.messager.services.data.remote.contracts.notifications.SingleItemNotificationRequest
import dev.timray.messager.services.data.remote.contracts.notifications.TokenKind
import dev.timray.messager.services.data.remote.contracts.notifications.TokenVerificationNotificationPayload
import dev.timray.messager.services.data.remote.contracts.notifications.TokenVerificationNotificationRequest
import dev.timray.messager.services.remote.data.dtos.notification.AccountNotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.DtoNotificationAccountStatus
import dev.timray.messager.services.remote.data.dtos.notification.DtoResourceAction
import dev.timray.messager.services.remote.data.dtos.notification.DtoTokenKind
import dev.timray.messager.services.remote.data.dtos.notification.MultipleItemNotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.NotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.ResourceName
import dev.timray.messager.services.remote.data.dtos.notification.SingleItemNotificationDto
import dev.timray.messager.services.remote.data.dtos.notification.TokenVerificationNotificationDto

fun NotificationRequest.toDTO(): NotificationDto =
    when (this) {
        is MultipleItemNotificationRequest -> {
            MultipleItemNotificationDto(
                resourceName = ResourceName.parse(resourceName),
                resourceIds = resourceIds,
            )
        }

        is SingleItemNotificationRequest -> {
            SingleItemNotificationDto(
                resourceName = ResourceName.parse(resourceName),
                resourceId = resourceId,
                action = action.map(),
            )
        }

        is AccountNotificationRequest -> {
            AccountNotificationDto(status = status.map())
        }

        is TokenVerificationNotificationRequest -> {
            when (payload) {
                TokenVerificationNotificationPayload.Failure -> {
                    TokenVerificationNotificationDto.Failure(
                        tokenKind = kind.map(),
                    )
                }

                is TokenVerificationNotificationPayload.Success -> {
                    TokenVerificationNotificationDto.Success(
                        tokenKind = kind.map(),
                        accessToken = payload.accessToken,
                    )
                }
            }
        }
    }

private fun TokenKind.map(): DtoTokenKind =
    when (this) {
        TokenKind.ACCOUNT_VERIFICATION -> DtoTokenKind.ACCOUNT_VERIFICATION
        TokenKind.PASSWORD_RESET -> DtoTokenKind.PASSWORD_RESET
    }

private fun NotificationAccountStatus.map() =
    when (this) {
        NotificationAccountStatus.NEW -> DtoNotificationAccountStatus.NEW
        NotificationAccountStatus.UPDATED -> DtoNotificationAccountStatus.UPDATED
    }

private fun ResourceAction.map(): DtoResourceAction =
    when (this) {
        ResourceAction.CREATE -> DtoResourceAction.CREATE
        ResourceAction.UPDATE -> DtoResourceAction.UPDATE
        ResourceAction.SOFT_DELETE -> DtoResourceAction.SOFT_DELETE
        ResourceAction.NONE -> DtoResourceAction.NONE
    }
