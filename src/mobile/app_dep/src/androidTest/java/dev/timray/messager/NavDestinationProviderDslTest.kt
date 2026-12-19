package dev.timray.messager

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import dev.timray.messager.navigation.dsl.destinationNavEntryProvider
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.FrontNavEntryGroup
import dev.timray.messager.navigation.keys.LandingScreenDestinationKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class NavDestinationProviderDslTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `returns correct entry`() {
        val expectedContentKey = LandingScreenDestinationKey.toString()

        composeTestRule.setContent {
            val provider = destinationNavEntryProvider() {
                destination<FrontNavEntryGroup, LandingScreenDestinationKey> {
                    entry {
                        Text("Test content")
                    }
                }
            }
            val entry = provider.invoke(LandingScreenDestinationKey)
            assertEquals(expectedContentKey, entry.contentKey)
        }
    }

    @Test
    fun `renders component`() {
        composeTestRule.setContent {
            val provider = destinationNavEntryProvider {
                destination<FrontNavEntryGroup, LandingScreenDestinationKey> {
                    entry {
                        Text("Test content")
                    }
                }
            }
            val entry = provider.invoke(LandingScreenDestinationKey)

            entry.Content()
        }

        val interaction = composeTestRule.onNodeWithText("Test content")
        interaction.assertExists()
    }


    @Test
    fun `renders correct layout`() {
        composeTestRule.setContent {
            val provider = destinationNavEntryProvider {
                destination<AuthNavEntryGroup.SignInNavEntryGroup, SignInNavDestinationKey.Identity> {
                    layout { content ->
                        Column() {
                            Text("Layout")
                            content()
                        }
                    }

                    entry {
                        Text("Sign in here")
                    }

                }
            }

            val entry = provider.invoke(SignInNavDestinationKey.Identity)

            entry.Content()
        }

        val layoutInteraction = composeTestRule.onNodeWithText("Layout")
        val interaction = composeTestRule.onNodeWithText("Sign in here")
        layoutInteraction.assertExists()
        interaction.assertExists()
    }
}