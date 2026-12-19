package dev.timray.messager.services

data class ErrorMessage(
    val title: String,
    val message: String,
    val onDismissed: (() -> Unit)? = null,
) : AppMessage
