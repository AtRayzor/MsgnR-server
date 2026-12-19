package dev.timray.messager.auth

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.timray.messager.screens.registration.RegistrationIdentityView
import io.kotest.core.spec.style.ShouldSpec

@OptIn(ExperimentalTestApi::class)
class SignInScreensTests :
    ShouldSpec({
        context("Email field") {
            should("should update when text is entered") {
                val identityScreenView = RegistrationIdentityView()

                runComposeUiTest {
                    setContent {
                    }
                }
            }
        }
    })
