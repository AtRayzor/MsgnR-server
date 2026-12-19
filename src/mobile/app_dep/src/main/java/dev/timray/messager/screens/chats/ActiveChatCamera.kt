package dev.timray.messager.screens.chats

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.timray.messager.components.CameraView
import dev.timray.messager.model.chats.ActiveChatViewModel
import dev.timray.messager.navigation.dsl.NavDestinationEntryProviderScope
import dev.timray.messager.navigation.keys.AppNavEntryGroup
import dev.timray.messager.navigation.keys.ChatNavDestinationKey

fun NavDestinationEntryProviderScope<AppNavEntryGroup.Chats, ChatNavDestinationKey.ActiveChatCamera>.content() {
    entry {
        val context = LocalContext.current
        val viewModel = hiltViewModel<ActiveChatViewModel, ActiveChatViewModel.Factory> { factory ->
            factory.create(key.activeChat)
        }
        val state by viewModel.state.collectAsState()
        val imageState by viewModel.imageState.collectAsStateWithLifecycle()
        val image = imageState.items.lastOrNull()

        CameraView(
            message = state.inputMessageText,
            onMessageChange = { viewModel.updateMessageText(it) },
            onCameraImageResult = {
                if (!it) return@CameraView
                viewModel.handleImageSaved(context)
            },
            bitmap = image?.bitmap,
            uri = image?.uri,
            onRequestPermissionResult = {
                if (!it) return@CameraView
                viewModel.handlePermissionGranted(context)
            },
            onSubmit = { viewModel.sendNewMessage() }
        )
    }
}