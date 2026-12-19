package dev.timray.messager.data.local.db

enum class SyncStatus(
    val value: Long,
) {
    NONE(0),
    CREATED(1),
    UPDATED(2),
    DELETE(3),
    ;

    companion object {
        fun fromLong(value: Long) =
            when (value) {
                0L -> NONE
                1L -> CREATED
                2L -> UPDATED
                3L -> DELETE
                else -> error("The value '$value' is out of range.")
            }
    }
}
