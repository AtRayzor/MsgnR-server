package dev.timray.messager.layout.chats

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import dev.timray.messager.app.LocalUserInfo
import dev.timray.messager.app.currentOrThrow
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.components.common.AvatarSize


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopAppBar() {
    val userInfo = LocalUserInfo.currentOrThrow

    TopAppBar(
        title = { Text("MessageR") },
        navigationIcon = {
            AvatarPlaceHolder(
                displayName = userInfo.displayName,
                size = AvatarSize.Medium
            )
        },
        actions = { TopBarActions() },
    )
}

@Composable
fun AppBottomBar(content: @Composable RowScope.() -> Unit) {
    NavigationBar {
        content()
    }
}