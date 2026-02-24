package dev.timray.messager

import androidx.compose.animation.core.animateIntSizeAsState
import dev.timray.messager.navigation.InternalNavigationState
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.PublicBackStackKey
import dev.timray.messager.navigation.RegistrationBackStackKey
import dev.timray.messager.navigation.SignInBackStackKey
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.runInterruptible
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
//        navigator.navigate { updateStack(RegistrationBackStackKey) { push(RegistrationNavDestination.Identity) } }

        assertEquals(RegistrationBackStackKey, navigator.currentLocation.backStackKey)
        assertEquals(RegistrationNavDestination.Identity, navigator.currentLocation.destination)
    }

    @Test
    fun `backstack is correctly updated when goToStart is called`() {
        val initialState = InternalNavigationState(
            backStackMap = mapOf(
                PublicBackStackKey to listOf(PublicNavDestination.Welcome),
                SignInBackStackKey to listOf(
                    SignInNavDestination.Identity,
                    SignInNavDestination.Password
                ),
            ),
            backStackKeyStack = listOf(PublicBackStackKey, SignInBackStackKey)
        )
        val navigator = Navigator(initialState)

        navigator.navigate { goToStart() }

        assertEquals(PublicBackStackKey, navigator.currentLocation.backStackKey)
        assertEquals(PublicNavDestination.Welcome, navigator.currentLocation.destination)
    }

    @Test
    fun `correct location is returned  pop is called on backstack`() {
        val initialState = InternalNavigationState(
            backStackMap = mapOf(
                PublicBackStackKey to listOf(PublicNavDestination.Welcome),
                SignInBackStackKey to listOf(
                    SignInNavDestination.Identity,
                    SignInNavDestination.Password
                ),
            ),
            backStackKeyStack = listOf(PublicBackStackKey, SignInBackStackKey)
        )
        val navigator = Navigator(initialState)


        navigator.navigate { updateStack { pop() } }

        assertEquals(SignInBackStackKey, navigator.currentLocation.backStackKey)
        assertEquals(SignInNavDestination.Identity, navigator.currentLocation.destination)
    }

    @Test
    fun `correct location is returned when a new stack is pushed`() {
        val initialState = InternalNavigationState(
            backStackMap = mapOf(
                PublicBackStackKey to listOf(PublicNavDestination.Welcome),
            ),
            backStackKeyStack = listOf(PublicBackStackKey, SignInBackStackKey)
        )
        val navigator = Navigator(initialState)


        navigator.navigate { updateStack(SignInBackStackKey) { push(SignInNavDestination.Identity) } }

        assertEquals(SignInBackStackKey, navigator.currentLocation.backStackKey)
        assertEquals(SignInNavDestination.Identity, navigator.currentLocation.destination)
    }
}