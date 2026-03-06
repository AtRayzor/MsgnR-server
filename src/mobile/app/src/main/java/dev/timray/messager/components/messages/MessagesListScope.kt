package dev.timray.messager.components.messages

import android.os.Message
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

interface MessagesDisplayScope {
    fun group(
        key: String,
        title: String,
        content: MessagesListScope.() -> Unit
    )
}


enum class MessageTarget {
    ToUser, FromUser
}

interface MessagesListScope {
    fun <T> items(
        items: List<T>,
        key: (T) -> String,
        messageTarget: (T) -> MessageTarget = { MessageTarget.ToUser },
        content: MessageListItemScope.(T) -> Unit
    )
}

internal data class DisplayGroup(
    val key: String,
    val title: String,
    val listScope: MessagesListScopeImpl
)

internal class MessagesDisplayScopeImpl : MessagesDisplayScope {
    private val _groups = mutableListOf<DisplayGroup>()
    val groups: List<DisplayGroup> get() = _groups

    override fun group(
        key: String,
        title: String,
        content: MessagesListScope.() -> Unit
    ) {
        val listScope =
            MessagesListScopeImpl().apply { content() }

        _groups.add(
            DisplayGroup(key = key, title = title, listScope = listScope)
        )
    }
}

internal class MessagesListScopeImpl : MessagesListScope {
    private val _items: MutableList<MessageListItemScopeImpl> = mutableListOf()
    val itemsList: List<MessageListItemScopeImpl> get() = _items

    override fun <T> items(
        items: List<T>,
        key: (T) -> String,
        messageTarget: (T) -> MessageTarget,
        content: MessageListItemScope.(T) -> Unit
    ) {
        val scopes = items.mapIndexed { idx, item ->
            val itemKey = key(item)
            MessageListItemScopeImpl(
                itemKey,
                idx,
                messageTarget(item) == MessageTarget.FromUser
            ).apply { content(item) }
        }
        _items.addAll(scopes)
    }
}

data class MessagesListContext(
    val horizontalPadding: Dp,
    val contentGap: Dp,
    val spacedBy: Dp,
    val gutterWidth: Dp,
)

interface MessageListItemScope {
    fun leading(content: @Composable () -> Unit)
    fun trailing(content: @Composable () -> Unit)
    fun main(content: @Composable () -> Unit)
}

internal data class MessageListItemProvider(
    val leading: (@Composable () -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val content: (@Composable () -> Unit)? = null,
)


internal class MessageListItemScopeImpl(
    val key: String,
    val index: Int,
    val isReversed: Boolean
) :
    MessageListItemScope {
    private var _provider = MessageListItemProvider()
    val provider: MessageListItemProvider get() = _provider

    override fun leading(content: @Composable (() -> Unit)) {
        _provider = _provider.copy(leading = content)
    }

    override fun trailing(content: @Composable (() -> Unit)) {
        _provider = _provider.copy(trailing = content)
    }

    override fun main(content: @Composable (() -> Unit)) {
        _provider = _provider.copy(content = content)
    }
}