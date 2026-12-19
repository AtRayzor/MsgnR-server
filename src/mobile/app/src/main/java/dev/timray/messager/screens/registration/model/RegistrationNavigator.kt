package dev.timray.messager.screens.registration.model

import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.RegistrationGroupKey
import dev.timray.messager.navigation.RegistrationScreensKey
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Qualifier
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RegistrationGroupNavigator

@Inject
@RegistrationGroupNavigator
@SingleIn(ViewModelScope::class)
@ContributesBinding(ViewModelScope::class, binding = binding<Navigator<RegistrationGroupKey>>())
class RegistrationNavigator :
    Navigator<RegistrationGroupKey>(RegistrationScreensKey.IdentityStageKey)
