package dev.timray.messager.screens.chats

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.navigation3.runtime.metadata
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.AppContentKey
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.AppSecondaryContentKey
import dev.timray.messager.navigation.keys.BottomSheetContentKey
import dev.timray.messager.navigation.keys.ChatNavDestinationKey
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.DialogContentKey


@OptIn(ExperimentalMaterial3Api::class)
fun NavDestinationProviderScope.chatScreens() {
    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.ActiveChat>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppSecondaryContentKey) },
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.EmojiSelectorDrawer>(
        viewModelScopeKey = { it.activeChatKey },
        additionalMetadata = metadata {
            put(
                ContentTypeMetadataKey,
                BottomSheetContentKey(ModalBottomSheetProperties(shouldDismissOnBackPress = true))
            )
        }
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.ChatList>(
        viewModelScopeKey = AppNavEntryGroup.Chats,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppContentKey) },
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.ActiveChatCamera>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppContentKey) }
    ) {
        content()
    }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.NewChat>(
        viewModelScopeKey = AppNavEntryGroup.Chats,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppSecondaryContentKey) },
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.NewGroupChat>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppSecondaryContentKey) },
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.Menu>(
        viewModelScopeKey = AppNavEntryGroup.Chats,
        additionalMetadata = metadata { put(ContentTypeMetadataKey, AppSecondaryContentKey) },
    ) { content() }

    destination<AppNavEntryGroup.Chats, ChatNavDestinationKey.MessageActionsMenuKey>(
        viewModelScopeKey = { it.activeChatKey },
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) { content() }
}

