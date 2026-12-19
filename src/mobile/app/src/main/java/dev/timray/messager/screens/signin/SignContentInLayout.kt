package dev.timray.messager.screens.signin

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import dev.timray.messager.layout.AuthContentLayout

@Composable
fun SignInContentLayout(
    subtitle: String,
    actions: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    AuthContentLayout(title = "Sign In", subtitle = subtitle, actions = actions, content = content)
}
