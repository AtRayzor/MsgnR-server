package dev.timray.messager.screens.auth.registration

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import dev.timray.messager.layout.AuthContentLayout

@Composable
fun RegistrationContentLayout(
    subtitle: String,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AuthContentLayout(
        title = "Registration",
        subtitle = subtitle,
        actions = actions,
        content = content,
    )
}
