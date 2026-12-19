package dev.timray.messager.layout.profile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.timray.messager.layout.BottomBarActions

@Composable
fun ProfileLayout(content: @Composable () -> Unit) {
    Scaffold(
        topBar = {

        },
        bottomBar = {
            BottomAppBar {
                BottomBarActions()
            }
        }
    ) { paddingValues ->
        Surface(modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()) {
            content()
        }
    }
}