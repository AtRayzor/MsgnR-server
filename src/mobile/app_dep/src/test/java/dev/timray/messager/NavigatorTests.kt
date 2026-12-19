package dev.timray.messager

import dev.timray.messager.navigation.InternalNavigationState
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.keys.AuthNavEntryGroup
import dev.timray.messager.navigation.keys.BaseNavDestinationKey
import dev.timray.messager.navigation.keys.CommonNavDestinationKey
import dev.timray.messager.navigation.keys.LandingScreenDestinationKey
import dev.timray.messager.navigation.keys.RegistrationNavDestinationKey
import dev.timray.messager.navigation.keys.SignInNavDestinationKey
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class NavigatorTests {
    @Test
    fun `backstack is correctly updated when push is called`() {
        val navigator = Navigator()
        navigator.navigate { updateStack { it.push(RegistrationNavDestinationKey.Identity) } }

        assertEquals(AuthNavEntryGroup.RegistrationNavEntryGroup, navigator.state.activeGroupKey)
        assertEquals(RegistrationNavDestinationKey.Identity, navigator.state.activeKey)
    }

    @Test
    fun `backstack is correctly updated when goToStart is called`() {
        val initialState = InternalNavigationState(
            startNavDestinationKey = LandingScreenDestinationKey
        )
        val navigator = Navigator(initialState)
        val expectedBackStack = listOf<BaseNavDestinationKey>(LandingScreenDestinationKey)

        navigator.navigate { resetToStart() }

        assertEquals(expectedBackStack, navigator.state.backStack)
    }

    @Test
    fun `start key push when empty`() {
        val initialState = InternalNavigationState(
            startNavDestinationKey = LandingScreenDestinationKey,
            backStack = listOf(CommonNavDestinationKey.Loading)
        )
        val navigator = Navigator(initialState)
        val expectedBackStack = listOf<BaseNavDestinationKey>(LandingScreenDestinationKey)

        navigator.navigate { updateStack { it.dropLast() } }

        assertEquals(expectedBackStack, navigator.state.backStack)
    }

    @Test
    fun `correct back stack is returned  pop is called on backstack`() {
        val initialState = InternalNavigationState(
            backStack = listOf<BaseNavDestinationKey>(
                LandingScreenDestinationKey,
                SignInNavDestinationKey.Identity
            )
        )
        val navigator = Navigator(initialState)
        val expectedBackStack = listOf<BaseNavDestinationKey>(LandingScreenDestinationKey)

        navigator.navigate { updateStack { it.dropLast() } }

        assertEquals(expectedBackStack, navigator.state.backStack)
    }

    @Test
    fun `correct location is returned when a new stack is pushed`() {
        val initialState = InternalNavigationState(
            backStack = listOf(LandingScreenDestinationKey, RegistrationNavDestinationKey.Identity)
        )
        val navigator = Navigator(initialState)


        navigator.navigate { updateStack { it.push(SignInNavDestinationKey.Password) } }

        assertEquals(AuthNavEntryGroup.SignInNavEntryGroup, navigator.state.activeGroupKey)
        assertEquals(SignInNavDestinationKey.Password, navigator.state.activeKey)
    }
}