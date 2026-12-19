package dev.timray.messager.screens.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.timray.messager.app.MainViewModel
import dev.timray.messager.navigation.dsl.NavDestinationProviderScope
import dev.timray.messager.navigation.keys.FrontNavEntryGroup
import dev.timray.messager.navigation.keys.LandingScreenDestinationKey
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import dev.timray.messager.ui.theme.LocalTheme

fun NavDestinationProviderScope.welcomeScreen() {

    destination<FrontNavEntryGroup, LandingScreenDestinationKey> {
        layout { content ->
            content()
        }

        entry {
            val theme = LocalTheme.current
            val headingStyle =
                theme
                    .typography
                    .displayLarge
                    .copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            val mainViewModel: MainViewModel = hiltViewModel()
            val navigator = mainViewModel.navigator
            val maxWidthModifier = Modifier.fillMaxWidth()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = maxWidthModifier,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            modifier = maxWidthModifier,
                            style = headingStyle,
                            text = buildAnnotatedString {
                                append("Welcome to ")
                                withStyle(
                                    style =
                                        headingStyle
                                            .copy(color = theme.colorScheme.primary)
                                            .toSpanStyle()
                                ) {
                                    append("MessageR")
                                }
                            },
                        )
                        Text(
                            text = subtitle,
                            style = theme.typography.titleSmall.copy(
                                color = theme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            ),
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            modifier = maxWidthModifier,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(RegistrationNavDestinationKey.Identity)
                                    }
                                }
                            }) {
                            Text(text = "Register")
                        }
                        ElevatedButton(
                            modifier = maxWidthModifier,
                            onClick = {
                                navigator.navigate {
                                    updateStack {
                                        it.push(SignInNavDestinationKey.Identity)
                                    }
                                }
                            }) {
                            Text(text = "Sign in")
                        }
                    }
                }

            }
        }
    }
}

const val subtitle =
    "A new era of secure and seamless " +
            "communication. Connect with " +
            "anyone, anywhere, with industry-" +
            "leading privacy and speed."