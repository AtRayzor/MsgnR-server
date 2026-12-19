package dev.timray.messager.services.remote.data.dtos.notification

sealed interface NotificationDto

sealed interface ResourceNotificationDto : NotificationDto {
    val resourceName: ResourceName
}

data class AccountVerificationNotificationDto(
    val successful: Boolean,
    val reason: AccountVerificationRequiredReason,
) : NotificationDto

enum class DtoTokenKind {
    ACCOUNT_VERIFICATION,

    PASSWORD_RESET,
}

sealed interface TokenVerificationNotificationDto : NotificationDto {
    val tokenKind: DtoTokenKind

    data class Success(
        override val tokenKind: DtoTokenKind,
        val accessToken: String,
    ) : TokenVerificationNotificationDto

    data class Failure(
        override val tokenKind: DtoTokenKind,
    ) : TokenVerificationNotificationDto
}

enum class DtoNotificationAccountStatus {
    NEW,
    UPDATED,
}

data class AccountNotificationDto(
    val status: DtoNotificationAccountStatus,
) : NotificationDto

enum class DtoResourceAction {
    CREATE,

    UPDATE,

    SOFT_DELETE,

    NONE,
}

data class SingleItemNotificationDto(
    override val resourceName: ResourceName,
    val resourceId: String,
    val action: DtoResourceAction,
) : NotificationDto,
    ResourceNotificationDto

data class MultipleItemNotificationDto(
    override val resourceName: ResourceName,
    val resourceIds: List<String>,
) : NotificationDto,
    ResourceNotificationDto
