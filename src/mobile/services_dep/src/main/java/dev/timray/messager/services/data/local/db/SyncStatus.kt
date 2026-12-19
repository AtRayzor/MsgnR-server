package dev.timray.messager.services.data.local.db

enum class SyncStatus(
    val value: Long,
) {
    NONE(0),
    CREATED(1),
    UPDATED(2),
    DELETE(3),
}
