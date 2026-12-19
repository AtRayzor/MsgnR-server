package dev.timray.messager.services.local

enum class SyncOperation(
    val value: Long,
) {
    CREATED(0),
    UPDATED(1),
    SOFT_DELETED(2),
    ;

    companion object {
        fun fromLong(value: Long): SyncOperation =
            when (value) {
                0L -> CREATED
                1L -> UPDATED
                2L -> SOFT_DELETED
                else -> error("The value '$value' is out of range.")
            }
    }
}
