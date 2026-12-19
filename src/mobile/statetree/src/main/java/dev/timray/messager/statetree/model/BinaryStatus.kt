package dev.timray.messager.statetree.model

enum class BinaryStatus {
    SUCCESS,
    FAILURE,
}

internal fun BinaryStatus.toStatus() =
    when (this) {
        BinaryStatus.SUCCESS -> Status.SUCCESS
        BinaryStatus.FAILURE -> Status.FAILURE
    }

internal fun Status.toBinaryStatusOrNull(): BinaryStatus? =
    when (this) {
        Status.FAILURE -> BinaryStatus.FAILURE
        Status.SUCCESS -> BinaryStatus.SUCCESS
        Status.RUNNING -> null
    }
