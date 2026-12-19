package dev.timray.messager.components

import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalFullyAuthorizedUserInfo
import dev.timray.messager.app.LocalUserInfo


@Composable
fun Authorized(content: @Composable () -> Unit) {
    val userInfo = LocalUserInfo.current

    if(userInfo != null) {
        content()
    }
}

@Composable
fun FullyAuthorized(content: @Composable () -> Unit) {
    val userInfo = LocalFullyAuthorizedUserInfo.current

    if (userInfo != null) {
        content()
    }
}