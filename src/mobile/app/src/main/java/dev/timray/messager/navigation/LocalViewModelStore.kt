package dev.timray.messager.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.HasDefaultViewModelProviderFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.ViewModelStoreNavEntryDecorator
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import dev.timray.messager.app.AppViewModelFactory
import dev.timray.messager.app.LocalAppViewModelFactory
import dev.zacsweers.metrox.viewmodel.ManualViewModelAssistedFactory

typealias ViewModelOwnerMap = Map<GroupKey, ViewModelStoreOwner>

val LocalViewModelStoreOwners =
    staticCompositionLocalOf<ViewModelOwnerMap> { emptyMap() }

val LocalViewModelStoreProvider =
    staticCompositionLocalOf<ViewModelStoreProvider> {
        error("No store provider was defined.")
    }

val LocalNavigatorScopedViewModelStoreOwner =
    staticCompositionLocalOf<ViewModelStoreOwner> { error("") }

@Composable
fun AppViewModelStoreProvider(
    mainNavigatorKey: GroupKey,
    content: @Composable () -> Unit,
) {
    val context = LocalActivity.current as ComponentActivity
    val viewModelProvider =
        rememberViewModelStoreProvider(
            parent = context,
            defaultFactory = LocalAppViewModelFactory.current,
        )
    rememberViewModelStoreOwner(
        provider = viewModelProvider,
        key = mainNavigatorKey,
    )

    CompositionLocalProvider(
        LocalViewModelStoreProvider provides viewModelProvider,
        LocalViewModelStoreOwner provides context,
    ) {
        CompositionLocalProvider(
            LocalViewModelStoreOwners provides
                rememberLocalViewModelStoreOwners(mainNavigatorKey),
        ) {
            content()
        }
    }
}

@Composable
fun rememberLocalViewModelStoreOwners(key: GroupKey): ViewModelOwnerMap {
    val owner = rememberViewModelStoreOwner()
    val currentOwners = LocalViewModelStoreOwners.current

    val updatedOwners =
        remember(key, owner, currentOwners) {
            currentOwners + (key to owner)
        }

    return updatedOwners
}

@Composable
fun rememberLocalViewModelStoreOwner(key: GroupKey): ViewModelStoreOwner {
    val provider = rememberViewModelStoreProvider()

    return rememberViewModelStoreOwner(key = key, provider = provider)
}

class LocalViewModelStoreOwnerDecorator<T : Any> :
    NavEntryDecorator<T>(
        decorate = { entry ->
            val navigatorKey =
                entry.metadata[LocalViewModeStoreOwnerMetadataKey]

            if (navigatorKey == null) {
                entry.Content()
            } else {
                LocalViewModelStoreOwnerProvider(navigatorKey = navigatorKey) {
                    entry.Content()
                }
            }
        },
    ) {
    companion object {
        fun useStoreKey(key: GroupKey) =
            metadata {
                put(
                    LocalViewModeStoreOwnerMetadataKey,
                    key,
                )
            }
    }

    object LocalViewModeStoreOwnerMetadataKey : NavMetadataKey<GroupKey>
}

@Composable
fun LocalViewModelStoreOwnerProvider(
    navigatorKey: GroupKey,
    content: @Composable () -> Unit,
) {
    val activity = LocalActivity.current
    val provider = LocalViewModelStoreProvider.current
    val owner =
        rememberViewModelStoreOwner(key = navigatorKey, provider = provider)

    DisposableEffect(provider, owner, navigatorKey, activity) {
        onDispose {
            if (activity?.isChangingConfigurations == true) {
                return@onDispose
            }

            owner.viewModelStore.clear()
            provider.clearKey(navigatorKey)
        }
    }

    CompositionLocalProvider(
        LocalViewModelStoreOwner provides owner,
    ) {
        content()
    }
}

@Composable
fun <T : Any> rememberLocalViewModelStoreNavEntryDecorator(
    navigatorKey: GroupKey,
): ViewModelStoreNavEntryDecorator<T> {
    val provider = LocalViewModelStoreProvider.current
    val localOwner = provider.getOrCreateOwner(navigatorKey)
    val decorator =
        rememberViewModelStoreNavEntryDecorator<T>(
            viewModelStoreOwner = localOwner,
        )

    return decorator
}

@Composable
inline fun <reified VM> sharedViewModel(groupKey: GroupKey): VM
        where VM : ViewModel =
    sharedViewModel(groupKey, groupKey)

@Composable
inline fun <reified K, reified VM> localViewModel(
    key: DestinationNavKey<K>,
): VM
        where K : GroupKey, VM : ViewModel = sharedViewModel<VM>(key.groupKey, key)

@Composable
inline fun <reified VM> sharedViewModel(
    storeKey: GroupKey,
    viewModelKey: Any,
): VM
        where VM : ViewModel {
    val provider = LocalViewModelStoreProvider.current
    val localOwner = provider.getOrCreateOwner(storeKey)

    return viewModel(
        viewModelStoreOwner = localOwner,
        key = viewModelKey.toString(),
    )
}

@Composable
inline fun <reified VM> sharedAssistedViewModel(
    storeKey: GroupKey,
    viewModelKey: Any,
): VM
        where VM : ViewModel {
    val provider = LocalViewModelStoreProvider.current
    val localOwner = provider.getOrCreateOwner(storeKey)
    val extras =
        when (localOwner) {
            is HasDefaultViewModelProviderFactory -> {
                localOwner.defaultViewModelCreationExtras
            }

            else -> {
                CreationExtras.Empty
            }
        }

    return viewModel(
        key = viewModelKey.toString(),
        viewModelStoreOwner = localOwner,
        extras = extras,
    )
}

@Composable
inline fun <reified VM : ViewModel> sharedAssistedViewModel(key: GroupKey): VM =
    sharedAssistedViewModel(key, key)

@Composable
inline fun <reified VM : ViewModel> localAssistedViewModel(key: DestinationNavKey<GroupKey>): VM =
    sharedAssistedViewModel(key.groupKey, key)

@Composable
inline fun <reified VM, reified F> sharedAssistedViewModel(
    storeKey: GroupKey,
    viewModelKey: Any,
    crossinline factory: F.(CreationExtras) -> VM,
): VM
        where VM : ViewModel, F : ManualViewModelAssistedFactory {
    val provider = LocalViewModelStoreProvider.current
    val localOwner = provider.getOrCreateOwner(storeKey)
    val appFactory = LocalAppViewModelFactory.current as AppViewModelFactory
    val extras =
        when (localOwner) {
            is HasDefaultViewModelProviderFactory -> {
                localOwner.defaultViewModelCreationExtras
            }

            else -> {
                CreationExtras.Empty
            }
        }

    return viewModel<VM>(
        key = viewModelKey.toString(),
        viewModelStoreOwner = localOwner,
        factory = appFactory.createManualAssistedViewModelFactory(F::class, extras, factory),
        extras = extras,
    )
}

@Composable
inline fun <reified VM, reified F> sharedAssistedViewModel(
    key: GroupKey,
    crossinline factory: F.(CreationExtras) -> VM,
): VM
        where VM : ViewModel, F : ManualViewModelAssistedFactory =
    sharedAssistedViewModel(key, key, factory)

@Composable
inline fun <reified VM, reified F> localAssistedViewModel(
    key: DestinationNavKey<GroupKey>,
    crossinline factory: F.(CreationExtras) -> VM,
): VM
        where VM : ViewModel, F : ManualViewModelAssistedFactory =
    sharedAssistedViewModel(key.groupKey, key, factory)
