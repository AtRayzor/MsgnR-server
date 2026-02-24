package dev.timray.messager.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.CommonNavDestination


@SuppressLint("ComposableNaming")
@Composable
fun EntryProviderScope<NavKey>.commonScreens() {
    entry<CommonNavDestination.Loading> {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }
    }

    entry<CommonNavDestination.Error> { destinationKey ->
        Text(destinationKey.message)
    }
}