package dev.timray.messager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import dagger.hilt.android.AndroidEntryPoint
import dev.timray.messager.navigation.BackstackAction
import dev.timray.messager.navigation.sectionEntryProviderBuilder
import dev.timray.messager.ui.theme.MessageRTheme


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MessageRTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Surface(modifier = Modifier.padding(innerPadding)) {
                        App()
                    }
                }
            }
        }
    }
}


@Composable
fun App(modifier: Modifier = Modifier) {
    val viewModel: MainViewModel = hiltViewModel()
    val navigator = viewModel.navigator
    val state by viewModel.state.collectAsState()

    when (state) {
        is MainAppState.Initial, MainAppState.Loading -> {
            Column(
                modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }

        is MainAppState.Loaded -> {
            val backstack = (state as MainAppState.Loaded).backstack;
            Column(modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                NavDisplay(
                    backStack = backstack,
                    onBack = { viewModel.navigator.navigate(BackstackAction.Pop) },
                    entryProvider = entryProvider {
                        sectionEntryProviderBuilder()
                    },
                )
            }
        }

        is MainAppState.Error -> {
            Text(text = "Error")
        }
    }
}


@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MessageRTheme {
        Greeting("Android")
    }
}
