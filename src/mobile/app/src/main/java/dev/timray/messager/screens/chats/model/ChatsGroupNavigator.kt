package dev.timray.messager.screens.chats.model

import dev.timray.messager.navigation.ChatScreensKey
import dev.timray.messager.navigation.ChatsGroupKey
import dev.timray.messager.navigation.Navigator
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@SingleIn(ViewModelScope::class)
@ContributesBinding(ViewModelScope::class, binding = binding<Navigator<ChatsGroupKey>>())
class ChatsGroupNavigator :
    Navigator<ChatsGroupKey>(
        destinationKey = ChatScreensKey.ChatListScreenKey,
    )
