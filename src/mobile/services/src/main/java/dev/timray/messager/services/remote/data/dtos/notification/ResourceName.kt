package dev.timray.messager.services.remote.data.dtos.notification

enum class ResourceName(
    val value: String,
) {
    CONTACT("Contact"),
    CONVERSATION("Conversation"),
    MESSAGE("Message"),
    USER_PROFILE("UserProfile"),
    ;

    companion object {
        fun parse(input: String) =
            entries.singleOrNull { entry -> entry.value == input }
                ?: error("The resource type '$input' is not recognized.")
    }
}
