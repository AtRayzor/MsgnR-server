package dev.timray.messager.screens.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.metadata
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.CommonNavEntryGroup
import dev.timray.messager.navigation.keys.ContentTypeMetadataKey
import dev.timray.messager.navigation.keys.DialogContentKey

fun NavDestinationProviderScope.commonScreens() {
    destination<CommonNavEntryGroup, CommonNavDestinationKey.Loading> {
        layout { content -> content() }

        entry {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }
    }

    destination<CommonNavEntryGroup, CommonNavDestinationKey.Notification>(
        additionalMetadata = metadata { put(ContentTypeMetadataKey, DialogContentKey) }
    ) { content() }
}