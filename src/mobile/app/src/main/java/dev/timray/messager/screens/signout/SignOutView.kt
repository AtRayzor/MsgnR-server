package dev.timray.messager.screens.signout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.EntryProviderScope
import dev.timray.messager.di.DefaultCoroutineDispatcher
import dev.timray.messager.navigation.AppGroupKey
import dev.timray.messager.navigation.DestinationNavKey
import dev.timray.messager.navigation.HomeScreensKey
import dev.timray.messager.navigation.SignOutScreenKey
import dev.timray.messager.navigation.getSharedNavigator
import dev.timray.messager.navigation.localViewModel
import dev.timray.messager.screens.ScreenView
import dev.timray.messager.services.auth.SignOutResult
import dev.timray.messager.services.auth.SignOutService
import dev.timray.messager.services.auth.waitForFirstOrElse
import dev.timray.messager.services.state.AppStateProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.ViewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

enum class SignOutState {
    IN_PROGRESS,
    SUCCESS,
    FAILURE,
}

@ViewModelKey
@SingleIn(ViewModelScope::class)
@ContributesIntoMap(ViewModelScope::class, binding = binding<ViewModel>())
class SignOutViewModel(
    private val signOutService: SignOutService,
    private val appStateProvider: AppStateProvider,
    @DefaultCoroutineDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {
    val state: StateFlow<SignOutState>
        field = MutableStateFlow(SignOutState.IN_PROGRESS)

    init {
        viewModelScope.launch(defaultDispatcher) { handleSignOut() }
    }

    private suspend fun handleSignOut() {
        when (signOutService.signOut()) {
            SignOutResult.SUCCESS -> {
                appStateProvider.stateFlow.waitForFirstOrElse(
                    timeout = 5.seconds,
                    fallback = { SignOutState.FAILURE },
                ) { SignOutState.SUCCESS }
            }

            SignOutResult.FAILURE -> {
                state.update { SignOutState.FAILURE }
            }
        }
    }
}

@Inject
@ContributesIntoSet(AppScope::class, binding = binding<ScreenView<AppGroupKey>>())
class SignOutView : ScreenView<AppGroupKey> {
    override val entryProvider: EntryProviderScope<DestinationNavKey<AppGroupKey>>.() -> Unit = {
        entry<SignOutScreenKey> { key ->
            val viewModel = localViewModel<AppGroupKey, SignOutViewModel>(key)
            val state by viewModel.state.collectAsStateWithLifecycle()
            val navigator = getSharedNavigator()
            val text =
                when (state) {
                    SignOutState.IN_PROGRESS -> "Signing out..."
                    SignOutState.SUCCESS -> "Sign out successful"
                    SignOutState.FAILURE -> "Sign out failed"
                }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(text)
            }

            LaunchedEffect(state) {
                if (state == SignOutState.SUCCESS) {
                    navigator.replaceAllWith(HomeScreensKey)
                }
            }
        }
    }
}
