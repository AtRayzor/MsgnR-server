package dev.timray.messager.components.messages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Reply
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

sealed class MessageAction {
    data class Reply(val id: String) : MessageAction()
}

@Composable
fun MessageActionsMenu(
    id: String,
    onItemClicked: (MessageAction) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.Center) {
        Column(
            modifier = Modifier.sizeIn(minWidth = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ListItem(
                modifier = Modifier.clickable(
                    enabled = true,
                    onClick = { onItemClicked(MessageAction.Reply(id)) }),
                leadingContent = {
                    Icon(imageVector = Icons.AutoMirrored.Outlined.Reply, contentDescription = null)
                },
                headlineContent = {
                    Text("Reply")
                }
            )
        }
    }
}