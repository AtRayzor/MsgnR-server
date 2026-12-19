package dev.timray.messager.data.remote.dtos.notification

enum class ResourceName(
    val value: String,
) {
    MESSAGE("Message"),
    CONTACT("Contact"),
    ;

    companion object {
        fun parse(input: String) = entries.singleOrNull { entry -> entry.value == input }
    }
}

sealed interface NotificationRequestDto {
    val resourceName: ResourceName
}

data class SingleItemNotificationRequestDto(
    override val resourceName: ResourceName,
    val resourceId: String,
) : NotificationRequestDto

data class MultipleItemNotificationRequestDto(
    override val resourceName: ResourceName,
    val resourceIds: List<String>,
) : NotificationRequestDto
