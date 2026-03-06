package dev.timray.messager.components.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.timray.messager.components.common.AvatarPlaceHolder
import dev.timray.messager.ui.theme.LocalColorScheme
import dev.timray.messager.ui.theme.LocalTypography

@Composable
fun MessagesDisplay(
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 12.dp,
    horizontalContentGap: Dp = 6.dp,
    minGutterWidth: Dp = 40.dp,
    spacedBy: Dp = 24.dp,
    content: MessagesDisplayScope.() -> Unit
) {
    val context by remember(horizontalPadding, horizontalContentGap, spacedBy, minGutterWidth) {
        mutableStateOf(
            MessagesListContext(
                horizontalPadding = horizontalPadding,
                contentGap = horizontalContentGap,
                spacedBy = spacedBy,
                minGutterWidth

            )
        )
    }


    val scope = MessagesDisplayScopeImpl().apply { content() }
    val typography = LocalTypography.current
    val colorScheme = LocalColorScheme.current

    val items = scope.groups.flatMap { group ->
        listOf(
            GroupListItem(
                group.key,
                group.title
            )
        ) + group.listScope.itemsList.map { MessageListItem(it) }
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.spacedBy(spacedBy),
    ) {
        items(
            items = items,
            key = { it.key },
            contentType = { "item" }) { item ->
            when (item) {
                is GroupListItem -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.height(16.dp)) {}
                        Text(
                            item.title,
                            style = typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                is MessageListItem -> context.run { item.scope.run { MessageItem() } }
            }
        }
    }
}


private sealed interface ListItem {
    val key: String
}

private data class GroupListItem(override val key: String, val title: String) : ListItem
private data class MessageListItem(val scope: MessageListItemScopeImpl) : ListItem {
    override val key: String get() = scope.key
}

@Preview
@Composable
fun DisplayPreview() {
    MessagesDisplay(modifier = Modifier/*.padding(vertical = 40.dp)*/) {
        group(key = "group1", title = "May 5") {
            items(
                items = (1..3).toList(),
                key = { "group1__$it" },
                messageTarget = {
                    if (it % 3 != 2) MessageTarget.FromUser else MessageTarget.ToUser
                }
            ) { value ->
                val userType = if (value % 3 != 2) MemberType.Contact else MemberType.User

                leading {
                    if (userType == MemberType.Contact) {
                        AvatarPlaceHolder(displayName = "Jack")
                    }
                }

                main {
                    ChatBubble(
                        id = value.toString(),
                        title = "Jack",
                        memberType = userType,
                        time = "7:0$value PM"
                    ) {
                        Text(
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " //+
                            //       "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet." +
                            //       " Pellentesque et sapien eu neque sodales accumsan id at lorem."
                        )
                    }
                }
            }
        }

        group(key = "group2", title = "May 6") {
            items(
                items = (1..5).toList(),
                key = { "group2__$it" },
                messageTarget = {
                    if (it % 3 != 2) MessageTarget.FromUser else MessageTarget.ToUser
                }
            ) { value ->
                val userType = if (value % 3 != 2) MemberType.Contact else MemberType.User

                leading {
                    if (userType == MemberType.Contact) {
                        AvatarPlaceHolder(displayName = "Jack")
                    }
                }

                main {
                    ChatBubble(
                        id = value.toString(),
                        title = "Jack",
                        memberType = userType,
                        time = $"4:0$value AM"
                    ) {
                        Text(
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " //+
                            //       "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet." +
                            //       " Pellentesque et sapien eu neque sodales accumsan id at lorem."
                        )
                    }
                }
            }
        }

        group(key = "group3", title = "May 7") {
            items(
                items = (1..4).toList(),
                key = { "group3__$it" },
                messageTarget = {
                    if (it % 3 != 2) MessageTarget.FromUser else MessageTarget.ToUser
                },
            ) { value ->
                val userType = if (value % 3 != 2) MemberType.Contact else MemberType.User

                leading {
                    if (userType == MemberType.Contact) {
                        AvatarPlaceHolder(displayName = "Jack")
                    }
                }

                main {
                    ChatBubble(
                        id = value.toString(),
                        title = "Jack",
                        memberType = userType,
                        time = "5:0$value PM"
                    ) {
                        Text(
                            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec nec mattis magna. " //+
                            //       "In hac habitasse platea dictumst. Ut sagittis elit sed gravida laoreet." +
                            //       " Pellentesque et sapien eu neque sodales accumsan id at lorem."
                        )
                    }
                }
            }
        }
    }
}