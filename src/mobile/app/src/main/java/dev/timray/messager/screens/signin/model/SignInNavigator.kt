package dev.timray.messager.screens.signin.model

import dev.timray.messager.navigation.GroupNavigationState
import dev.timray.messager.navigation.Navigator
import dev.timray.messager.navigation.SignInGroupKey
import dev.timray.messager.navigation.SignInScreensKey
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelScope

@SingleIn(ViewModelScope::class)
@ContributesBinding(ViewModelScope::class, binding = binding<Navigator<SignInGroupKey>>())
class SignInNavigator :
    Navigator<SignInGroupKey>(
        initialStateFactory = {
            GroupNavigationState.create(SignInGroupKey, SignInScreensKey.IdentityStageKey)
        },
    )
