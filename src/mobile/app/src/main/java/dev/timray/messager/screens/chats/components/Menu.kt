package dev.timray.messager.screens.chats.components

/*fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.Menu>.content() {
    layout {content ->
        val navigator = LocalNavigator.currentOrThrow

        SecondaryContentLayout(
            title = "Menu",
            onBackArrowClick = { navigator.navigate { updateStack { it.dropLast() } } },
            content = content
        )
    }

    entry {
        val viewModel = hiltViewModel<AppScreensViewModel, AppScreensViewModel.Factory> { factory ->
            factory.create()
        }
        val navigator = LocalNavigator.currentOrThrow


        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ListItem(
                    modifier = Modifier
                        .clickable(enabled = true, onClick = { viewModel.requestSignOut() }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "sign out"
                        )
                    },
                    headlineContent = { Text("Sign out") },
                )

                ListItem(
                    modifier = Modifier
                        .clickable(enabled = true, onClick = {
                            navigator.navigate {
                                updateStack {
                                    it.push(AddressBookNavDestinationKey.ContactsViewDestination)
                                }
                            }
                        }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Contacts,
                            contentDescription = "contacts"
                        )
                    },
                    headlineContent = { Text("Contacts") },
                )

                ListItem(
                    modifier = Modifier
                        .clickable(
                            enabled = true,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(SettingsNavDestinationKey.Profile)
                                    }
                                }
                            }),
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "profile"
                        )
                    },
                    headlineContent = { Text("Profile") },
                )
            }
        }
    }
}*/
