package dev.timray.messager.screens.chats

/*@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<ChatsGroupKey>>())
class EmojiSelectorDrawer : ScreenView<ChatsGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<ChatsGroupKey>>.() -> Unit = {
        entry { }
    }
}

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.EmojiSelectorDrawer>.content() {
    entry {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel =
            hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory> { factory ->
                factory.create(key.activeChatKey)
            }
        val set = viewModel.emojiSet
        var query by remember { mutableStateOf("") }
        var searchResponse by remember { mutableStateOf(emptyList<UnicodeEmoji>()) }

        if (set != null) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppSearchBar(
                    query = query,
                    onQueryChange = {
                        query = it
                        searchResponse =
                            if (it.isNotEmpty()) {
                                viewModel.emojiSearch(query)
                            } else {
                                emptyList()
                            }
                    },
                    onSearch = { searchResponse = viewModel.emojiSearch(query) },
                )

                if (query.isEmpty()) {
                    EmojiPicker(
                        set = set,
                        onEmojiPicked = { emojiItem ->
                            viewModel.appendToMessageText(emojiItem.emoji)
                            navigator.navigate { updateStack { it.dropLast() } }
                        },
                    )
                } else {
                    if (searchResponse.isNotEmpty()) {
                        EmojiPicker(emojis = searchResponse, onEmojiPicked = { })
                    } else {
                    }
                }
            }
        }
    }
}*/
