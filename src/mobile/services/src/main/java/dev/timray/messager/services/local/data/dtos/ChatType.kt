package dev.timray.messager.services.local.data.dtos

enum class ChatType(
    val value: Long,
) {
    PAIR(0L),
    GROUP(1L),
    ;

    companion object {
        fun fromLong(value: Long): ChatType =
            when (value) {
                0L -> PAIR
                1L -> GROUP
                else -> error("Invalid input, '$value'. Only 0 or 1 may be mapped to 'ChatType'.")
            }
    }
}
