package dev.timray.messager.navigation

import androidx.navigation3.runtime.NavKey
import dev.timray.messager.navigation.destinations.AccountNavDestination
import dev.timray.messager.navigation.destinations.AppNavDestination
import dev.timray.messager.navigation.destinations.CommonNavDestination
import dev.timray.messager.navigation.destinations.PublicNavDestination
import dev.timray.messager.navigation.destinations.RegistrationNavDestination
import dev.timray.messager.navigation.destinations.SignInNavDestination

sealed class BackStackKey<out K : NavKey>(val requireAuthorization: Boolean = false)

object PublicBackStackKey : BackStackKey<PublicNavDestination>()
object RegistrationBackStackKey : BackStackKey<RegistrationNavDestination>()
object SignInBackStackKey : BackStackKey<SignInNavDestination>()
object AccountBackStackKey : BackStackKey<AccountNavDestination>(true)
object AppBackStackKey : BackStackKey<AppNavDestination>(true)
object CommonBackStackKey : BackStackKey<CommonNavDestination>()